package com.lumiyaviewer.lumiya.utils;

import com.google.vr.cardboard.VrSettingsProviderContract;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: StringUtils.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\f\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0007J\u0014\u0010\t\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u0001H\u0007¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/StringUtils;", "", "()V", "countOccurrences", "", VrSettingsProviderContract.SETTING_VALUE_KEY, "", "character", "", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class StringUtils {
    public static final StringUtils INSTANCE = new StringUtils();

    private StringUtils() {
    }

    @JvmStatic
    public static final int countOccurrences(String value, char character) {
        Intrinsics.checkNotNullParameter(value, "value");
        String $this$count$iv = value;
        int count$iv = 0;
        for (int i = 0; i < $this$count$iv.length(); i++) {
            char element$iv = $this$count$iv.charAt(i);
            if (element$iv == character) {
                count$iv++;
            }
        }
        return count$iv;
    }

    @JvmStatic
    public static final String toString(Object value) {
        if (value != null) {
            return value.toString();
        }
        return null;
    }
}
