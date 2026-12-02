package com.lumiyaviewer.lumiya.slproto.avatar;

import java.util.Arrays;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLAvatarParamColor.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0015\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0004\b\u0016\u0018\u0000 \u00102\u00020\u0001:\u0002\u000f\u0010B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0013\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\u000e\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rJ\b\u0010\u000e\u001a\u00020\u000bH\u0016R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamColor;", "", "colorOperation", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamColor$ColorOperation;", "colorValues", "", "(Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamColor$ColorOperation;[I)V", "equals", "", "obj", "getColor", "", "f", "", "hashCode", "ColorOperation", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLAvatarParamColor {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public final ColorOperation colorOperation;
    private final int[] colorValues;

    @JvmStatic
    public static final int colorAdd(int i, int i2) {
        return INSTANCE.colorAdd(i, i2);
    }

    @JvmStatic
    public static final int colorLerp(int i, int i2, float f) {
        return INSTANCE.colorLerp(i, i2, f);
    }

    @JvmStatic
    public static final int colorMult(int i, int i2) {
        return INSTANCE.colorMult(i, i2);
    }

    public SLAvatarParamColor(ColorOperation colorOperation, int[] colorValues) {
        Intrinsics.checkNotNullParameter(colorOperation, "colorOperation");
        Intrinsics.checkNotNullParameter(colorValues, "colorValues");
        this.colorOperation = colorOperation;
        this.colorValues = colorValues;
    }

    /* JADX INFO: compiled from: SLAvatarParamColor.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0006\b\u0086\u0081\u0002\u0018\u0000 \u00062\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0006B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamColor$ColorOperation;", "", "(Ljava/lang/String;I)V", "Default", "Blend", "Multiply", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum ColorOperation {
        Default,
        Blend,
        Multiply;

        private static final /* synthetic */ ColorOperation[] $VALUES = values();
        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

        /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
        public static final Companion INSTANCE = new Companion(null);

        public static EnumEntries<ColorOperation> getEntries() {
            return $ENTRIES;
        }

        @JvmStatic
        public static final ColorOperation[] valuesCustom() {
            return INSTANCE.valuesCustom();
        }

        /* JADX INFO: compiled from: SLAvatarParamColor.kt */
        @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamColor$ColorOperation$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamColor$ColorOperation;", "()[Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamColor$ColorOperation;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
        public static final class Companion {
            public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
                this();
            }

            private Companion() {
            }

            @JvmStatic
            public final ColorOperation[] valuesCustom() {
                return ColorOperation.values();
            }
        }
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !Intrinsics.areEqual(getClass(), obj.getClass())) {
            return false;
        }
        SLAvatarParamColor other = (SLAvatarParamColor) obj;
        if (this.colorOperation != other.colorOperation) {
            return false;
        }
        return Arrays.equals(this.colorValues, other.colorValues);
    }

    public final int getColor(float f) {
        if (this.colorValues.length == 0) {
            return 0;
        }
        if (this.colorValues.length == 1) {
            return this.colorValues[0];
        }
        int length = this.colorValues.length - 1;
        float f2 = length * f;
        int i = (int) f2;
        int i2 = i + 1;
        if (i >= length) {
            return this.colorValues[length];
        }
        return INSTANCE.colorLerp(this.colorValues[i], this.colorValues[i2], f2 - i);
    }

    public int hashCode() {
        return (this.colorOperation.hashCode() * 31) + Arrays.hashCode(this.colorValues);
    }

    /* JADX INFO: compiled from: SLAvatarParamColor.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0007\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u0004H\u0007J \u0010\u0007\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\tH\u0007J\u0018\u0010\n\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u0004H\u0007¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLAvatarParamColor$Companion;", "", "()V", "colorAdd", "", "i", "i2", "colorLerp", "f", "", "colorMult", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final int colorAdd(int i, int i2) {
            int i3 = (i & 255) + (i2 & 255);
            int i4 = ((i >> 8) & 255) + ((i2 >> 8) & 255);
            int i5 = ((i2 >> 16) & 255) + ((i >> 16) & 255);
            int i6 = ((i >> 24) & 255) + ((i2 >> 24) & 255);
            if (i3 > 255) {
                i3 = 255;
            }
            if (i4 > 255) {
                i4 = 255;
            }
            if (i5 > 255) {
                i5 = 255;
            }
            return ((i6 <= 255 ? i6 : 255) << 24) | (i5 << 16) | (i4 << 8) | i3;
        }

        @JvmStatic
        public final int colorLerp(int i, int i2, float f) {
            float f2 = 1.0f - f;
            int round = Math.round(((i & 255) * f2) + ((i2 & 255) * f));
            int i3 = 255;
            int round2 = Math.round((((i >> 8) & 255) * f2) + (((i2 >> 8) & 255) * f));
            int round3 = Math.round((((i >> 16) & 255) * f2) + (((i2 >> 16) & 255) * f));
            int round4 = Math.round((((i >> 24) & 255) * f2) + (((i2 >> 24) & 255) * f));
            if (round < 0) {
                round = 0;
            } else if (round > 255) {
                round = 255;
            }
            if (round2 < 0) {
                round2 = 0;
            } else if (round2 > 255) {
                round2 = 255;
            }
            if (round3 < 0) {
                round3 = 0;
            } else if (round3 > 255) {
                round3 = 255;
            }
            if (round4 < 0) {
                i3 = 0;
            } else if (round4 <= 255) {
                i3 = round4;
            }
            return (i3 << 24) | (round3 << 16) | (round2 << 8) | round;
        }

        @JvmStatic
        public final int colorMult(int i, int i2) {
            int i3 = ((i & 255) * (i2 & 255)) / 255;
            int i4 = (((i >> 8) & 255) * ((i2 >> 8) & 255)) / 255;
            int i5 = (((i >> 16) & 255) * ((i2 >> 16) & 255)) / 255;
            int i6 = (((i >> 24) & 255) * ((i2 >> 24) & 255)) / 255;
            if (i3 > 255) {
                i3 = 255;
            }
            if (i4 > 255) {
                i4 = 255;
            }
            if (i5 > 255) {
                i5 = 255;
            }
            return ((i6 <= 255 ? i6 : 255) << 24) | (i5 << 16) | (i4 << 8) | i3;
        }
    }
}
