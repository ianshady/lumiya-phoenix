package com.lumiyaviewer.lumiya.slproto.avatar;

import android.content.res.AssetManager;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDException;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDValueTypeException;
import com.lumiyaviewer.lumiya.slproto.types.ImmutableVector;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLAvatarParamBuilder.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\b\u0000\u0018\u0000 \u00032\u00020\u0001:\u0001\u0003B\u0005¢\u0006\u0002\u0010\u0002¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamBuilder;", "", "()V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLAvatarParamBuilder {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final void buildParams(SLAvatarParams.ParamSet[] paramSetArr, Map<Integer, SLAvatarParams.ParamSet> map) {
        INSTANCE.buildParams(paramSetArr, map);
    }

    /* JADX INFO: compiled from: SLAvatarParamBuilder.kt */
    @Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010%\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J1\u0010\u0003\u001a\u00020\u00042\u000e\u0010\u0005\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00070\u00062\u0012\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u00070\tH\u0007¢\u0006\u0002\u0010\u000bJ\u001a\u0010\f\u001a\u0004\u0018\u00010\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamBuilder$Companion;", "", "()V", "buildParams", "", "paramSetArr", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$ParamSet;", "map", "", "", "([Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$ParamSet;Ljava/util/Map;)V", "vectorFromNode", "Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;", "lLSDNode", "Lcom/lumiyaviewer/lumiya/slproto/llsd/LLSDNode;", "str", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final void buildParams(SLAvatarParams.ParamSet[] paramSetArr, Map<Integer, SLAvatarParams.ParamSet> map) {
            LLSDNode parseXML;
            MeshIndex valueOf;
            String str;
            String str2;
            String str3;
            LLSDNode byIndex;
            ImmutableList immutableList;
            String str4;
            String str5 = "skeleton";
            String str6 = "tgaFile";
            String str7 = "driven";
            String str8 = "meshIndex";
            String str9 = "paramAlpha";
            String str10 = "paramColor";
            Intrinsics.checkNotNullParameter(paramSetArr, "paramSetArr");
            Intrinsics.checkNotNullParameter(map, "map");
            Exception eShared = null;
            try {
                AssetManager assetManager = LumiyaApp.INSTANCE.getAssetManager();
                if (assetManager != null) {
                    InputStream open = assetManager.open("character/avatar_params.xml", 3);
                    Intrinsics.checkNotNullExpressionValue(open, "open(...)");
                    LLSDNode parseXML2 = LLSDNode.INSTANCE.parseXML(open, "UTF-8");
                    int count = parseXML2.getCount();
                    int i = 0;
                    while (i < count) {
                        LLSDNode byIndex2 = parseXML2.byIndex(i);
                        LLSDNode byKey = byIndex2.byKey("params");
                        int count2 = byKey.getCount();
                        ImmutableList.Builder builder = ImmutableList.builder();
                        AssetManager assetManager2 = assetManager;
                        int i2 = 0;
                        while (true) {
                            parseXML = parseXML2;
                            int count3 = count2;
                            if (i2 >= count3) {
                                break;
                            }
                            try {
                                LLSDNode byIndex3 = byKey.byIndex(i2);
                                SLAvatarParamColor sLAvatarParamColor = null;
                                SLAvatarParamAlpha sLAvatarParamAlpha = null;
                                if (byIndex3.keyExists(str10)) {
                                    LLSDNode byKey2 = byIndex3.byKey(str10);
                                    LLSDNode byKey3 = byKey2.byKey("values");
                                    int[] iArr = new int[byKey3.getCount()];
                                    int length = iArr.length;
                                    for (int i3 = 0; i3 < length; i3++) {
                                        iArr[i3] = byKey3.byIndex(i3).asInt();
                                    }
                                    sLAvatarParamColor = new SLAvatarParamColor(SLAvatarParamColor.ColorOperation.valueOf(byKey2.byKey("opcode").asString()), iArr);
                                }
                                if (byIndex3.keyExists(str9)) {
                                    LLSDNode byKey4 = byIndex3.byKey(str9);
                                    sLAvatarParamAlpha = new SLAvatarParamAlpha((float) byKey4.byKey("domain").asDouble(), byKey4.keyExists(str6) ? byKey4.byKey(str6).asString() : null, byKey4.byKey("skipIfZero").asBoolean(), byKey4.byKey("multiplyBlend").asBoolean());
                                }
                                if (byIndex3.keyExists(str8)) {
                                    valueOf = MeshIndex.valueOf(byIndex3.byKey(str8).asString());
                                } else {
                                    valueOf = null;
                                }
                                ImmutableList immutableList2 = null;
                                if (!byIndex3.keyExists(str7)) {
                                    str = str7;
                                    str2 = str8;
                                    str3 = str9;
                                    byIndex = byIndex2;
                                    immutableList = null;
                                } else {
                                    ImmutableList.Builder builder2 = ImmutableList.builder();
                                    LLSDNode byKey5 = byIndex3.byKey(str7);
                                    int i4 = 0;
                                    int count4 = byKey5.getCount();
                                    while (i4 < count4) {
                                        LLSDNode byIndex4 = byKey5.byIndex(i4);
                                        builder2.add(new SLAvatarParams.DrivenParam(byIndex4.byKey("driven_id").asInt(), (float) byIndex4.byKey("min1").asDouble(), (float) byIndex4.byKey("max1").asDouble(), (float) byIndex4.byKey("min2").asDouble(), (float) byIndex4.byKey("max2").asDouble()));
                                        i4++;
                                        byIndex2 = byIndex2;
                                        immutableList2 = immutableList2;
                                        count4 = count4;
                                        str7 = str7;
                                        str8 = str8;
                                        str9 = str9;
                                    }
                                    str = str7;
                                    str2 = str8;
                                    str3 = str9;
                                    byIndex = byIndex2;
                                    immutableList = builder2.build();
                                }
                                ImmutableMap immutableMap = null;
                                if (!byIndex3.keyExists(str5)) {
                                    str4 = str5;
                                } else {
                                    EnumMap enumMap = new EnumMap(SLSkeletonBoneID.class);
                                    LLSDNode byKey6 = byIndex3.byKey(str5);
                                    int i5 = 0;
                                    int count5 = byKey6.getCount();
                                    while (i5 < count5) {
                                        LLSDNode byIndex5 = byKey6.byIndex(i5);
                                        SLSkeletonBoneID sLSkeletonBoneID = SLSkeletonBoneID.bones.get(byIndex5.byKey("bone_id").asString());
                                        if (sLSkeletonBoneID != null) {
                                            enumMap.put(sLSkeletonBoneID, new SLAvatarParams.SkeletonParamDefinition(vectorFromNode(byIndex5, "scale"), vectorFromNode(byIndex5, TypedValues.CycleType.S_WAVE_OFFSET)));
                                        }
                                        i5++;
                                        str5 = str5;
                                    }
                                    str4 = str5;
                                    immutableMap = Maps.immutableEnumMap(enumMap);
                                }
                                ImmutableList.Builder builder3 = builder;
                                builder3.add(new SLAvatarParams.AvatarParam(valueOf, (float) byIndex3.byKey("minValue").asDouble(), (float) byIndex3.byKey("maxValue").asDouble(), (float) byIndex3.byKey("defValue").asDouble(), byIndex3.byKey("morph").asBoolean(), sLAvatarParamColor, sLAvatarParamAlpha, immutableList, immutableMap));
                                i2++;
                                builder = builder3;
                                byIndex2 = byIndex;
                                parseXML2 = parseXML;
                                str10 = str10;
                                count2 = count3;
                                byKey = byKey;
                                count = count;
                                str5 = str4;
                                open = open;
                                i = i;
                                str6 = str6;
                                str7 = str;
                                str8 = str2;
                                str9 = str3;
                            } catch (LLSDException e) {
                                e = e;
                            }
                        }
                        String str11 = str5;
                        String str12 = str6;
                        String str13 = str7;
                        String str14 = str8;
                        String str15 = str9;
                        String str16 = str10;
                        InputStream open2 = open;
                        int count6 = count;
                        int i6 = i;
                        LLSDNode byIndex6 = byIndex2;
                        int value = byIndex6.byKey("setId").asInt();
                        int value2 = byIndex6.byKey("appearanceIndex").asInt();
                        SLVisualParamID sLVisualParamIDValueOf = SLVisualParamID.valueOf(byIndex6.byKey("setName").asString());
                        ImmutableList immutableListBuild = builder.build();
                        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
                        SLAvatarParams.ParamSet paramSet = new SLAvatarParams.ParamSet(value, value2, sLVisualParamIDValueOf, immutableListBuild);
                        map.put(Integer.valueOf(paramSet.id), paramSet);
                        if (paramSet.appearanceIndex != -1) {
                            paramSetArr[paramSet.appearanceIndex] = paramSet;
                        }
                        i = i6 + 1;
                        parseXML2 = parseXML;
                        assetManager = assetManager2;
                        str10 = str16;
                        count = count6;
                        str5 = str11;
                        open = open2;
                        str6 = str12;
                        str7 = str13;
                        str8 = str14;
                        str9 = str15;
                    }
                    open.close();
                    return;
                }
                return;
            } catch (LLSDException e3) {
                eShared = e3;
            } catch (IOException e4) {
                eShared = e4;
            }
            Debug.Warning(eShared);
        }

        private final ImmutableVector vectorFromNode(LLSDNode lLSDNode, String str) throws LLSDValueTypeException {
            if (!lLSDNode.keyExists(str)) {
                return null;
            }
            LLSDNode byKey = lLSDNode.byKey(str);
            return new ImmutableVector((float) byKey.byKey("x").asDouble(), (float) byKey.byKey("y").asDouble(), (float) byKey.byKey("z").asDouble());
        }
    }
}
