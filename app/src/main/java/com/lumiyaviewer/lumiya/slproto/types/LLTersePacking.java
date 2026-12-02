package com.lumiyaviewer.lumiya.slproto.types;

import androidx.core.view.InputDeviceCompat;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;

/* JADX INFO: compiled from: LLTersePacking.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\b\n\u0002\b\u0007\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J \u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\u0004H\u0007J \u0010\t\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00042\u0006\u0010\b\u001a\u00020\u0004H\u0007J\u0010\u0010\n\u001a\u00020\u00062\u0006\u0010\u0005\u001a\u00020\u0006H\u0007J(\u0010\u000b\u001a\u00020\u00042\u0006\u0010\u0007\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\u00042\u0006\u0010\f\u001a\u00020\u0004H\u0002¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/types/LLTersePacking;", "", "()V", "U16_to_float", "", "i", "", "f", "f2", "U8_to_float", "getSignedByte", "int_dequantize", "f3", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LLTersePacking {
    public static final LLTersePacking INSTANCE = new LLTersePacking();

    private LLTersePacking() {
    }

    @JvmStatic
    public static final float U16_to_float(int i, float f, float f2) {
        return INSTANCE.int_dequantize(1.5259022E-5f, i, f, f2);
    }

    @JvmStatic
    public static final float U8_to_float(int i, float f, float f2) {
        return INSTANCE.int_dequantize(0.003921569f, i, f, f2);
    }

    @JvmStatic
    public static final int getSignedByte(int i) {
        int i2 = i & 255;
        return i2 >= 128 ? i2 + InputDeviceCompat.SOURCE_ANY : i2;
    }

    private final float int_dequantize(float f, int i, float f2, float f3) {
        float f4 = f3 - f2;
        float f5 = (i * f * f4) + f2;
        if (Math.abs(f5) < f4 * f) {
            return 0.0f;
        }
        return f5;
    }
}
