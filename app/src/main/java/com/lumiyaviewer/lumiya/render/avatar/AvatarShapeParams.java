package com.lumiyaviewer.lumiya.render.avatar;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarAppearance;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarShapeParams.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\u0018\u0000 \r2\u00020\u0001:\u0001\rB\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0013\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\u0006\u0010\b\u001a\u00020\tJ\u000e\u0010\n\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\tJ\b\u0010\f\u001a\u00020\tH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarShapeParams;", "", "visualParamValues", "", "([I)V", "equals", "", "other", "getParamCount", "", "getParamValue", "index", "hashCode", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AvatarShapeParams {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int PARAM_COUNT = 218;
    private final int[] visualParamValues;

    public /* synthetic */ AvatarShapeParams(int[] iArr, DefaultConstructorMarker defaultConstructorMarker) {
        this(iArr);
    }

    @JvmStatic
    public static final AvatarShapeParams create(AvatarShapeParams avatarShapeParams, AvatarAppearance avatarAppearance) {
        return INSTANCE.create(avatarShapeParams, avatarAppearance);
    }

    @JvmStatic
    public static final AvatarShapeParams create(AvatarShapeParams avatarShapeParams, int[] iArr) {
        return INSTANCE.create(avatarShapeParams, iArr);
    }

    private AvatarShapeParams(int[] visualParamValues) {
        this.visualParamValues = visualParamValues;
    }

    public boolean equals(Object other) {
        if (other instanceof AvatarShapeParams) {
            return Arrays.equals(this.visualParamValues, ((AvatarShapeParams) other).visualParamValues);
        }
        return false;
    }

    public final int getParamCount() {
        return 218;
    }

    public final int getParamValue(int index) {
        if (index < 0 || index >= 218) {
            return 0;
        }
        return this.visualParamValues[index];
    }

    public int hashCode() {
        return Arrays.hashCode(this.visualParamValues);
    }

    /* JADX INFO: compiled from: AvatarShapeParams.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0015\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001a\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\u00062\u0006\u0010\b\u001a\u00020\tH\u0007J\u001a\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\u00062\u0006\u0010\n\u001a\u00020\u000bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/render/avatar/AvatarShapeParams$Companion;", "", "()V", "PARAM_COUNT", "", "create", "Lcom/lumiyaviewer/lumiya/render/avatar/AvatarShapeParams;", "previous", "avatarAppearance", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarAppearance;", "values", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final AvatarShapeParams create(AvatarShapeParams previous, AvatarAppearance avatarAppearance) {
            int[] iArr;
            Intrinsics.checkNotNullParameter(avatarAppearance, "avatarAppearance");
            Debug.Log("DrawableAvatar: new appearance for avatar " + avatarAppearance.Sender_Field.ID + ", numParams = " + avatarAppearance.VisualParam_Fields.size() + ", appData = " + avatarAppearance.AppearanceData_Fields.size());
            int size = avatarAppearance.AppearanceData_Fields.size();
            for (int i = 0; i < size; i++) {
                AvatarAppearance.AppearanceData appearanceData = avatarAppearance.AppearanceData_Fields.get(i);
                Intrinsics.checkNotNullExpressionValue(appearanceData, "get(...)");
                AvatarAppearance.AppearanceData appData = appearanceData;
                Debug.Printf("appData[%d]: appVer %d, cofVer %d, flags 0x%x", Integer.valueOf(i), Integer.valueOf(appData.AppearanceVersion), Integer.valueOf(appData.CofVersion), Integer.valueOf(appData.Flags));
            }
            int[] values = new int[218];
            for (int j = 0; j < 218; j++) {
                values[j] = j < avatarAppearance.VisualParam_Fields.size() ? avatarAppearance.VisualParam_Fields.get(j).ParamValue : (previous == null || (iArr = previous.visualParamValues) == null) ? 0 : iArr[j];
            }
            return new AvatarShapeParams(values, null);
        }

        @JvmStatic
        public final AvatarShapeParams create(AvatarShapeParams previous, int[] values) {
            Intrinsics.checkNotNullParameter(values, "values");
            int[] result = values;
            if (result.length != 218) {
                int[] resized = new int[218];
                System.arraycopy(result, 0, resized, 0, Math.min(result.length, 218));
                if (result.length < 218 && previous != null) {
                    System.arraycopy(previous.visualParamValues, result.length, resized, result.length, 218 - result.length);
                }
                result = resized;
            }
            return new AvatarShapeParams(result, null);
        }
    }
}
