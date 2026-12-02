package com.lumiyaviewer.lumiya.slproto.avatar;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.lumiyaviewer.lumiya.slproto.types.ImmutableVector;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import java.util.HashMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLAvatarParams.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\b\b\u0016\u0018\u0000 \u00042\u00020\u0001:\u0006\u0003\u0004\u0005\u0006\u0007\bB\u0005¢\u0006\u0002\u0010\u0002¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams;", "", "()V", "AvatarParam", "Companion", "DrivenParam", "ParamSet", "SkeletonParamDefinition", "SkeletonParamValue", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLAvatarParams {
    public static final int NUM_PARAMS = 218;
    public static final ImmutableMap<Integer, ParamSet> paramByIDs;
    public static final ParamSet[] paramDefs = new ParamSet[218];

    /* JADX INFO: compiled from: SLAvatarParams.kt */
    @Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001Bi\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\u0005\u0012\u0006\u0010\b\u001a\u00020\t\u0012\b\u0010\n\u001a\u0004\u0018\u00010\u000b\u0012\b\u0010\f\u001a\u0004\u0018\u00010\r\u0012\u000e\u0010\u000e\u001a\n\u0012\u0004\u0012\u00020\u0010\u0018\u00010\u000f\u0012\u0014\u0010\u0011\u001a\u0010\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020\u0014\u0018\u00010\u0012¢\u0006\u0002\u0010\u0015R\u0010\u0010\u0007\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0018\u0010\u000e\u001a\n\u0012\u0004\u0012\u00020\u0010\u0018\u00010\u000f8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0002\u001a\u0004\u0018\u00010\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\t8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u0004\u0018\u00010\r8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u0004\u0018\u00010\u000b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\u0011\u001a\u0010\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020\u0014\u0018\u00010\u00128\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$AvatarParam;", "", "meshIndex", "Lcom/lumiyaviewer/lumiya/slproto/avatar/MeshIndex;", "minValue", "", "maxValue", "defValue", "morph", "", "paramColor", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamColor;", "paramAlpha", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamAlpha;", "drivenParams", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$DrivenParam;", "skeletonParams", "Lcom/google/common/collect/ImmutableMap;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLSkeletonBoneID;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$SkeletonParamDefinition;", "(Lcom/lumiyaviewer/lumiya/slproto/avatar/MeshIndex;FFFZLcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamColor;Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamAlpha;Lcom/google/common/collect/ImmutableList;Lcom/google/common/collect/ImmutableMap;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class AvatarParam {
        public final float defValue;
        public final ImmutableList<DrivenParam> drivenParams;
        public final float maxValue;
        public final MeshIndex meshIndex;
        public final float minValue;
        public final boolean morph;
        public final SLAvatarParamAlpha paramAlpha;
        public final SLAvatarParamColor paramColor;
        public final ImmutableMap<SLSkeletonBoneID, SkeletonParamDefinition> skeletonParams;

        public AvatarParam(MeshIndex meshIndex, float minValue, float maxValue, float defValue, boolean morph, SLAvatarParamColor paramColor, SLAvatarParamAlpha paramAlpha, ImmutableList<DrivenParam> immutableList, ImmutableMap<SLSkeletonBoneID, SkeletonParamDefinition> immutableMap) {
            this.meshIndex = meshIndex;
            this.minValue = minValue;
            this.maxValue = maxValue;
            this.defValue = defValue;
            this.morph = morph;
            this.paramColor = paramColor;
            this.paramAlpha = paramAlpha;
            this.drivenParams = immutableList;
            this.skeletonParams = immutableMap;
        }
    }

    /* JADX INFO: compiled from: SLAvatarParams.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0005\u0018\u00002\u00020\u0001B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0005\u0012\u0006\u0010\u0007\u001a\u00020\u0005\u0012\u0006\u0010\b\u001a\u00020\u0005¢\u0006\u0002\u0010\tR\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$DrivenParam;", "", "drivenID", "", "min1", "", "max1", "min2", "max2", "(IFFFF)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class DrivenParam {
        public final int drivenID;
        public final float max1;
        public final float max2;
        public final float min1;
        public final float min2;

        public DrivenParam(int drivenID, float min1, float max1, float min2, float max2) {
            this.drivenID = drivenID;
            this.min1 = min1;
            this.max1 = max1;
            this.min2 = min2;
            this.max2 = max2;
        }
    }

    /* JADX INFO: compiled from: SLAvatarParams.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B+\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b¢\u0006\u0002\u0010\nR\u0010\u0010\u0004\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$ParamSet;", "", "id", "", "appearanceIndex", "name", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLVisualParamID;", "params", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$AvatarParam;", "(IILcom/lumiyaviewer/lumiya/slproto/avatar/SLVisualParamID;Lcom/google/common/collect/ImmutableList;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class ParamSet {
        public final int appearanceIndex;
        public final int id;
        public final SLVisualParamID name;
        public final ImmutableList<AvatarParam> params;

        public ParamSet(int id, int appearanceIndex, SLVisualParamID name, ImmutableList<AvatarParam> params) {
            Intrinsics.checkNotNullParameter(name, "name");
            Intrinsics.checkNotNullParameter(params, "params");
            this.id = id;
            this.appearanceIndex = appearanceIndex;
            this.name = name;
            this.params = params;
        }
    }

    /* JADX INFO: compiled from: SLAvatarParams.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0019\u0012\b\u0010\u0002\u001a\u0004\u0018\u00010\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0003¢\u0006\u0002\u0010\u0005R\u0012\u0010\u0004\u001a\u0004\u0018\u00010\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0002\u001a\u0004\u0018\u00010\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$SkeletonParamDefinition;", "", "scale", "Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;", TypedValues.CycleType.S_WAVE_OFFSET, "(Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;Lcom/lumiyaviewer/lumiya/slproto/types/ImmutableVector;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class SkeletonParamDefinition {
        public final ImmutableVector offset;
        public final ImmutableVector scale;

        public SkeletonParamDefinition(ImmutableVector scale, ImmutableVector offset) {
            this.scale = scale;
            this.offset = offset;
        }
    }

    /* JADX INFO: compiled from: SLAvatarParams.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005R\u0010\u0010\u0004\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParams$SkeletonParamValue;", "", "scale", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", TypedValues.CycleType.S_WAVE_OFFSET, "(Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class SkeletonParamValue {
        public final LLVector3 offset;
        public final LLVector3 scale;

        public SkeletonParamValue(LLVector3 scale, LLVector3 offset) {
            Intrinsics.checkNotNullParameter(scale, "scale");
            Intrinsics.checkNotNullParameter(offset, "offset");
            this.scale = scale;
            this.offset = offset;
        }
    }

    static {
        HashMap hashMap = new HashMap();
        SLAvatarParamBuilder.INSTANCE.buildParams(paramDefs, hashMap);
        ImmutableMap<Integer, ParamSet> immutableMapCopyOf = ImmutableMap.copyOf((Map) hashMap);
        Intrinsics.checkNotNullExpressionValue(immutableMapCopyOf, "copyOf(...)");
        paramByIDs = immutableMapCopyOf;
    }
}
