package com.lumiyaviewer.lumiya.slproto.baker;

import android.content.res.AssetManager;
import androidx.core.view.ViewCompat;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.openjpeg.OpenJPEG;
import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAvatarParamAlpha;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAvatarParamColor;
import com.lumiyaviewer.lumiya.slproto.avatar.SLAvatarParams;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: BakeLayer.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0015\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0016\u0018\u00002\u00020\u0001Bo\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u0007\u0012\u0006\u0010\u000b\u001a\u00020\u0007\u0012\u0006\u0010\f\u001a\u00020\u0007\u0012\b\u0010\r\u001a\u0004\u0018\u00010\u000e\u0012\u0006\u0010\u000f\u001a\u00020\u0007\u0012\b\u0010\u0010\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0011\u001a\u00020\u0007\u0012\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013¢\u0006\u0002\u0010\u0014J\u0016\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aJ\u0016\u0010\u001b\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aJ(\u0010\u001c\u001a\u00020\t2\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001d\u001a\u00020\u00132\u0006\u0010\u001e\u001a\u00020\t2\u0006\u0010\u001f\u001a\u00020\tH\u0002J\u0010\u0010 \u001a\u00020\t2\u0006\u0010\u0019\u001a\u00020\u001aH\u0002R\u0012\u0010\b\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0004\u001a\u0004\u0018\u00010\u00058\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0002\u001a\u0004\u0018\u00010\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\u0004\u0018\u00010\u000e8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0012\u001a\u0004\u0018\u00010\u00138\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0011\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0010\u001a\u0004\u0018\u00010\u00038\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006!"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/baker/BakeLayer;", "", "layerName", "", "globalColor", "Lcom/lumiyaviewer/lumiya/slproto/baker/SLAvatarGlobalColor;", "hasFixedColor", "", "fixedColor", "", "isRenderPassBump", "visibilityMask", "writeAllChannels", "localTexture", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "localTextureAlphaOnly", "tgaTexture", "tgaFileIsMask", "paramIDs", "", "(Ljava/lang/String;Lcom/lumiyaviewer/lumiya/slproto/baker/SLAvatarGlobalColor;ZIZZZLcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;ZLjava/lang/String;Z[I)V", "Bake", "", "openJPEG", "Lcom/lumiyaviewer/lumiya/openjpeg/OpenJPEG;", "bakeProcess", "Lcom/lumiyaviewer/lumiya/slproto/baker/BakeProcess;", "BakeAlpha", "getColorByParamList", "ints", "i", "i2", "getNetColor", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class BakeLayer {
    public int fixedColor;
    public SLAvatarGlobalColor globalColor;
    public boolean hasFixedColor;
    public boolean isRenderPassBump;
    public String layerName;
    public AvatarTextureFaceIndex localTexture;
    public boolean localTextureAlphaOnly;
    public int[] paramIDs;
    public boolean tgaFileIsMask;
    public String tgaTexture;
    public boolean visibilityMask;
    public boolean writeAllChannels;

    /* JADX INFO: compiled from: BakeLayer.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[SLAvatarParamColor.ColorOperation.values().length];
            try {
                iArr[SLAvatarParamColor.ColorOperation.Blend.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[SLAvatarParamColor.ColorOperation.Default.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[SLAvatarParamColor.ColorOperation.Multiply.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public BakeLayer(String layerName, SLAvatarGlobalColor globalColor, boolean hasFixedColor, int fixedColor, boolean isRenderPassBump, boolean visibilityMask, boolean writeAllChannels, AvatarTextureFaceIndex localTexture, boolean localTextureAlphaOnly, String tgaTexture, boolean tgaFileIsMask, int[] paramIDs) {
        this.layerName = layerName;
        this.globalColor = globalColor;
        this.hasFixedColor = hasFixedColor;
        this.fixedColor = fixedColor;
        this.isRenderPassBump = isRenderPassBump;
        this.visibilityMask = visibilityMask;
        this.writeAllChannels = writeAllChannels;
        this.localTexture = localTexture;
        this.localTextureAlphaOnly = localTextureAlphaOnly;
        this.tgaTexture = tgaTexture;
        this.tgaFileIsMask = tgaFileIsMask;
        this.paramIDs = paramIDs;
    }

    private final int getColorByParamList(BakeProcess bakeProcess, int[] ints, int i, int i2) {
        SLAvatarParams.AvatarParam avatarParam;
        SLAvatarParamColor paramColor;
        int colorAdd;
        BakeLayer bakeLayer = this;
        int[] iArr = ints;
        boolean z = false;
        if (Intrinsics.areEqual(bakeLayer.layerName, "lipstick")) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("Baking: lipstick start color %08x default %08x", Arrays.copyOf(new Object[]{Integer.valueOf(i), Integer.valueOf(i2)}, 2));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            Debug.Log(str);
        }
        int i4 = i;
        int length = iArr.length;
        int i3 = 0;
        int i5 = 0;
        while (i5 < length) {
            int i6 = iArr[i5];
            SLAvatarParams.ParamSet paramSet = SLAvatarParams.paramByIDs.get(Integer.valueOf(i6));
            if (paramSet != null && (paramColor = (avatarParam = paramSet.params.get(i3)).paramColor) != null) {
                z = true;
                Intrinsics.checkNotNull(avatarParam);
                float paramWeight = bakeProcess.getParamWeight$app_debug(i6, avatarParam);
                int color = paramColor.getColor(paramWeight);
                if (Intrinsics.areEqual(bakeLayer.layerName, "lipstick")) {
                    StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
                    String str2 = String.format("Baking: lipstick color param weight %ff color %08x", Arrays.copyOf(new Object[]{Float.valueOf(paramWeight), Integer.valueOf(color)}, 2));
                    Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
                    Debug.Log(str2);
                }
                switch (WhenMappings.$EnumSwitchMapping$0[paramColor.colorOperation.ordinal()]) {
                    case 1:
                        colorAdd = SLAvatarParamColor.INSTANCE.colorLerp(i4, color, paramWeight);
                        break;
                    case 2:
                        colorAdd = SLAvatarParamColor.INSTANCE.colorAdd(i4, color);
                        break;
                    case 3:
                        colorAdd = SLAvatarParamColor.INSTANCE.colorMult(i4, color);
                        break;
                    default:
                        colorAdd = i4;
                        break;
                }
                if (Intrinsics.areEqual(bakeLayer.layerName, "lipstick")) {
                    StringCompanionObject stringCompanionObject3 = StringCompanionObject.INSTANCE;
                    String str3 = String.format("Baking: after op, lipstick color result %08x", Arrays.copyOf(new Object[]{Integer.valueOf(colorAdd)}, 1));
                    Intrinsics.checkNotNullExpressionValue(str3, "format(...)");
                    Debug.Log(str3);
                }
                i4 = colorAdd;
            }
            i5++;
            i3 = 0;
            bakeLayer = this;
            iArr = ints;
        }
        return !z ? i2 : i4;
    }

    private final int getNetColor(BakeProcess bakeProcess) {
        boolean z;
        int[] paramIDs = this.paramIDs;
        int colorByParamList = 0;
        if (paramIDs == null) {
            paramIDs = new int[0];
        }
        int i = 0;
        while (true) {
            if (i >= paramIDs.length) {
                z = false;
                break;
            }
            SLAvatarParams.ParamSet paramSet = SLAvatarParams.paramByIDs.get(Integer.valueOf(paramIDs[i]));
            if (paramSet != null && paramSet.params.get(0).paramColor != null) {
                z = true;
                break;
            }
            i++;
        }
        SLAvatarGlobalColor gc = this.globalColor;
        if (z) {
            if (gc != null) {
                colorByParamList = getColorByParamList(bakeProcess, gc.getParamIDs(), 0, 0);
            } else if (this.hasFixedColor) {
                colorByParamList = this.fixedColor;
            }
            return getColorByParamList(bakeProcess, paramIDs, colorByParamList, colorByParamList);
        }
        if (gc != null) {
            return getColorByParamList(bakeProcess, gc.getParamIDs(), 0, 0);
        }
        if (this.hasFixedColor) {
            return this.fixedColor;
        }
        return -1;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r2v12 */
    /* JADX WARN: Type inference failed for: r2v14 */
    /* JADX WARN: Type inference failed for: r2v20 */
    /* JADX WARN: Type inference failed for: r2v21 */
    /* JADX WARN: Type inference failed for: r2v22 */
    /* JADX WARN: Type inference failed for: r2v23 */
    /* JADX WARN: Type inference failed for: r2v24 */
    /* JADX WARN: Type inference failed for: r2v31 */
    /* JADX WARN: Type inference failed for: r2v32 */
    /* JADX WARN: Type inference failed for: r2v45 */
    /* JADX WARN: Type inference failed for: r2v46 */
    /* JADX WARN: Type inference failed for: r2v51 */
    /* JADX WARN: Type inference failed for: r2v52 */
    /* JADX WARN: Type inference failed for: r2v53 */
    /* JADX WARN: Type inference failed for: r2v8 */
    public final void Bake(OpenJPEG openJPEG, BakeProcess bakeProcess) {
        InputStream inputStream;
        Throwable th;
        Exception e;
        boolean r2 = false;
        boolean z;
        int[] iArr;
        boolean z2;
        Throwable th2;
        Intrinsics.checkNotNullParameter(openJPEG, "openJPEG");
        Intrinsics.checkNotNullParameter(bakeProcess, "bakeProcess");
        int netColor = getNetColor(bakeProcess);
        OpenJPEG openJPEG2 = new OpenJPEG(openJPEG.width, openJPEG.height, 4, 4, 0, 0);
        OpenJPEG openJPEG3 = new OpenJPEG(openJPEG.width, openJPEG.height, 4, 4, 0, ViewCompat.MEASURED_STATE_MASK);
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("Baking: layer %s net_color 0x%08x.", Arrays.copyOf(new Object[]{this.layerName, Integer.valueOf(netColor)}, 2));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        Debug.Log(str);
        int[] iArr2 = this.paramIDs;
        if (iArr2 == null) {
            iArr2 = new int[0];
        }
        int length = iArr2.length;
        boolean z3 = false;
        int i = 0;
        boolean z4 = true;
        while (i < length) {
            int i2 = iArr2[i];
            z2 = z4;
            SLAvatarParams.ParamSet paramSet = SLAvatarParams.paramByIDs.get(Integer.valueOf(i2));
            if (paramSet != null) {
                iArr = iArr2;
                SLAvatarParams.AvatarParam avatarParam = paramSet.params.get(0);
                SLAvatarParamAlpha sLAvatarParamAlpha = avatarParam.paramAlpha;
                if (sLAvatarParamAlpha != null && sLAvatarParamAlpha.tgaFile != null) {
                    Intrinsics.checkNotNull(avatarParam);
                    float paramWeight$app_debug = bakeProcess.getParamWeight$app_debug(i2, avatarParam);
                    boolean z5 = z4;
                    if (z4) {
                        if (!sLAvatarParamAlpha.multiplyBlend) {
                            openJPEG3.setComponent(3, (byte) 0);
                        }
                        z2 = false;
                    } else {
                        z2 = z5;
                    }
                    if ((paramWeight$app_debug == 0.0f) && sLAvatarParamAlpha.skipIfZero) {
                        boolean z6 = z2;
                        length = length;
                    } else {
                        boolean z7 = z3 || sLAvatarParamAlpha.multiplyBlend;
                        try {
                            AssetManager assetManager = LumiyaApp.INSTANCE.getAssetManager();
                            Intrinsics.checkNotNull(assetManager);
                            length = length;
                            try {
                                InputStream inputStreamOpen = assetManager.open("tga/" + sLAvatarParamAlpha.tgaFile);
                                try {
                                    inputStream = inputStreamOpen;
                                    Intrinsics.checkNotNull(inputStream);
                                    OpenJPEG openJPEG4 = new OpenJPEG(inputStream, OpenJPEG.ImageFormat.TGA, true, true, sLAvatarParamAlpha.domain, paramWeight$app_debug, false);
                                    StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
                                    try {
                                        String str2 = String.format("Baking: layer %s: applying alpha (weight %f domain %f) mask texture %s, width %d, height %d, num_comps %d", Arrays.copyOf(new Object[]{this.layerName, Float.valueOf(paramWeight$app_debug), Float.valueOf(sLAvatarParamAlpha.domain), sLAvatarParamAlpha.tgaFile, Integer.valueOf(openJPEG4.getWidth()), Integer.valueOf(openJPEG4.getHeight()), Integer.valueOf(openJPEG4.getNumComponents())}, 7));
                                        Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
                                        Debug.Log(str2);
                                        openJPEG3.blendAlpha(openJPEG4, !sLAvatarParamAlpha.multiplyBlend);
                                        Unit unit = Unit.INSTANCE;
                                        try {
                                            CloseableKt.closeFinally(inputStreamOpen, null);
                                        } catch (Exception e8) {
                                            e = e8;
                                            e.printStackTrace();
                                        }
                                    } catch (Throwable th3) {
                                        th2 = th3;
                                        try {
                                            throw th2;
                                        } catch (Throwable th4) {
                                            CloseableKt.closeFinally(inputStreamOpen, th2);
                                            throw th4;
                                        }
                                    }
                                } catch (Throwable th5) {
                                    th2 = th5;
                                }
                            } catch (Exception e2) {
                                e = e2;
                                e.printStackTrace();
                                boolean z8 = z2;
                            }
                        } catch (Exception e3) {
                            e = e3;
                            length = length;
                        }
                        boolean z9 = z2;
                        z3 = z7;
                    }
                }
            } else {
                iArr = iArr2;
            }
            i++;
            iArr2 = iArr;
            length = length;
            z4 = z2;
        }
        InputStream inputStream2 = null;
        boolean r3 = false;
        inputStream2 = null;
        boolean z10 = false;
        AvatarTextureFaceIndex avatarTextureFaceIndex = this.localTexture;
        if (avatarTextureFaceIndex != null) {
            try {
                List<OpenJPEG> localTexture$app_debug = bakeProcess.getLocalTexture$app_debug(avatarTextureFaceIndex);
                {
                    if (localTexture$app_debug != null) {
                        boolean z11 = false;
                        for (OpenJPEG openJPEG5 : localTexture$app_debug) {
                            StringCompanionObject stringCompanionObject3 = StringCompanionObject.INSTANCE;
                            List<OpenJPEG> list = localTexture$app_debug;
                            InputStream inputStream3 = inputStream2;
                            String str3 = String.format("Baking: layer %s: applying local texture, writeAllChannels %s", Arrays.copyOf(new Object[]{this.layerName, Boolean.valueOf(this.writeAllChannels)}, 2));
                            Intrinsics.checkNotNullExpressionValue(str3, "format(...)");
                            Debug.Log(str3);
                            openJPEG2.draw(openJPEG5, -1, false);
                            z11 = true;
                            localTexture$app_debug = list;
                            inputStream2 = inputStream3;
                        }
                        r3 = z11;
                        z10 = false;
                    } else {
                        StringCompanionObject stringCompanionObject4 = StringCompanionObject.INSTANCE;
                        String str4 = String.format("Baking: layer %s: missing local texture", Arrays.copyOf(new Object[]{this.layerName}, 1));
                        Intrinsics.checkNotNullExpressionValue(str4, "format(...)");
                        Debug.Log(str4);
                        z10 = true;
                        r3 = false;
                    }
                }
            } catch (BakeProcess.DefaultTextureException e5) {
                inputStream = inputStream2;
                StringCompanionObject stringCompanionObject5 = StringCompanionObject.INSTANCE;
                String str5 = String.format("Baking: layer %s: default local texture", Arrays.copyOf(new Object[]{this.layerName}, 1));
                Intrinsics.checkNotNullExpressionValue(str5, "format(...)");
                Debug.Log(str5);
                z10 = true;
            }
        }
        String str6 = this.tgaTexture;
        if (str6 != null) {
            try {
                try {
                    AssetManager assetManager2 = LumiyaApp.INSTANCE.getAssetManager();
                    Intrinsics.checkNotNull(assetManager2);
                    InputStream inputStreamOpen2 = assetManager2.open("tga/" + str6);
                    try {
                        InputStream inputStream4 = inputStreamOpen2;
                        Intrinsics.checkNotNull(inputStream4);
                        OpenJPEG openJPEG6 = new OpenJPEG(inputStream4, OpenJPEG.ImageFormat.TGA, this.tgaFileIsMask, false, 0.0f, 0.0f, false);
                        StringCompanionObject stringCompanionObject6 = StringCompanionObject.INSTANCE;
                        String str7 = this.layerName;
                        String str8 = this.tgaTexture;
                        boolean z12 = r3;
                        try {
                            String str9 = String.format("Baking: layer %s: applying tga texture %s, writeAllChannels %s, width %d, height %d, num_comps %d", Arrays.copyOf(new Object[]{str7, str8, Boolean.valueOf(this.writeAllChannels), Integer.valueOf(openJPEG6.getWidth()), Integer.valueOf(openJPEG6.getHeight()), Integer.valueOf(openJPEG6.getNumComponents())}, 6));
                            Intrinsics.checkNotNullExpressionValue(str9, "format(...)");
                            Debug.Log(str9);
                            openJPEG2.draw(openJPEG6, -1, false);
                            r3 = true;
                            r2 = true;
                            try {
                                Unit unit2 = Unit.INSTANCE;
                                CloseableKt.closeFinally(inputStreamOpen2, null);
                            } catch (Throwable th6) {
                                th = th6;
                                try {
                                    throw th;
                                } catch (Throwable th7) {
                                    CloseableKt.closeFinally(inputStreamOpen2, th);
                                    throw th7;
                                }
                            }
                        } catch (Throwable th8) {
                            th = th8;
                            r3 = z12;
                        }
                    } catch (Throwable th9) {
                        boolean z13 = r3;
                        th = th9;
                        r3 = r3;
                    }
                } catch (Exception e6) {
                    e = e6;
                    boolean z14 = r3;
                    e.printStackTrace();
                    r2 = r3;
                }
            } catch (Exception e7) {
                e = e7;
                e.printStackTrace();
                r2 = r3;
            }
        } else {
            boolean z15 = r3;
            r2 = r3;
        }
        if (!r2) {
            z = false;
            openJPEG2.setComponent(0, (byte) -1);
            openJPEG2.setComponent(1, (byte) -1);
            openJPEG2.setComponent(2, (byte) -1);
            openJPEG2.setComponent(3, (byte) -1);
        } else {
            z = false;
        }
        openJPEG2.blendAlpha(openJPEG3, z);
        if (z10) {
            return;
        }
        if (this.isRenderPassBump) {
            openJPEG.drawBump(openJPEG2, netColor, this.writeAllChannels, z3);
        } else {
            openJPEG.draw(openJPEG2, netColor, this.writeAllChannels);
        }
    }

    public final void BakeAlpha(OpenJPEG openJPEG, BakeProcess bakeProcess) {
        Intrinsics.checkNotNullParameter(openJPEG, "openJPEG");
        Intrinsics.checkNotNullParameter(bakeProcess, "bakeProcess");
        if (this.isRenderPassBump) {
            return;
        }
        String tgaTextureName = this.tgaTexture;
        if (tgaTextureName != null) {
            try {
                AssetManager assetManager = LumiyaApp.INSTANCE.getAssetManager();
                Intrinsics.checkNotNull(assetManager);
                InputStream inputStreamOpen = assetManager.open("tga/" + tgaTextureName);
                try {
                    InputStream open = inputStreamOpen;
                    Intrinsics.checkNotNull(open);
                    OpenJPEG openJPEG2 = new OpenJPEG(open, OpenJPEG.ImageFormat.TGA, this.tgaFileIsMask, false, 0.0f, 0.0f, false);
                    StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
                    String str = String.format("Baking: layer %s: applying tga alpha mask %swidth %d, height %d, num_comps %d", Arrays.copyOf(new Object[]{this.layerName, this.tgaTexture, Integer.valueOf(openJPEG2.getWidth()), Integer.valueOf(openJPEG2.getHeight()), Integer.valueOf(openJPEG2.getNumComponents())}, 5));
                    Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                    Debug.Log(str);
                    openJPEG.blendAlpha(openJPEG2, false);
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(inputStreamOpen, null);
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(inputStreamOpen, th);
                        throw th2;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        AvatarTextureFaceIndex localTextureIndex = this.localTexture;
        if (localTextureIndex != null) {
            try {
                List<OpenJPEG> localTexture$app_debug = bakeProcess.getLocalTexture$app_debug(localTextureIndex);
                if (localTexture$app_debug != null) {
                    for (OpenJPEG openJPEG3 : localTexture$app_debug) {
                        StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
                        String str2 = String.format("Baking: layer %s: applying local texture alpha", Arrays.copyOf(new Object[]{this.layerName}, 1));
                        Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
                        Debug.Log(str2);
                        openJPEG.blendAlpha(openJPEG3, false);
                    }
                }
            } catch (BakeProcess.DefaultTextureException e2) {
                StringCompanionObject stringCompanionObject3 = StringCompanionObject.INSTANCE;
                String str3 = String.format("Baking: layer %s: default local texture for alpha", Arrays.copyOf(new Object[]{this.layerName}, 1));
                Intrinsics.checkNotNullExpressionValue(str3, "format(...)");
                Debug.Log(str3);
            }
        }
    }
}
