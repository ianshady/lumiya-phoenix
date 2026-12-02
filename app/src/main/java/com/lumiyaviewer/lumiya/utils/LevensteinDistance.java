package com.lumiyaviewer.lumiya.utils;

import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LevensteinDistance.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\r\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u0006H\u0007¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/LevensteinDistance;", "", "()V", "computeLevensteinDistance", "", "charSequence", "", "charSequence2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LevensteinDistance {
    public static final LevensteinDistance INSTANCE = new LevensteinDistance();

    private LevensteinDistance() {
    }

    @JvmStatic
    public static final int computeLevensteinDistance(CharSequence charSequence, CharSequence charSequence2) {
        Intrinsics.checkNotNullParameter(charSequence, "charSequence");
        Intrinsics.checkNotNullParameter(charSequence2, "charSequence2");
        CharSequence s1 = charSequence;
        CharSequence s2 = charSequence2;
        int i = 0;
        if (Intrinsics.areEqual(s1, s2)) {
            return 0;
        }
        int i2 = 1;
        if (s1.length() == 0) {
            return s2.length();
        }
        if (s2.length() == 0) {
            return s1.length();
        }
        if (s1.length() < s2.length()) {
            s1 = s2;
            s2 = s1;
        }
        int m = s1.length();
        int n = s2.length();
        int[] v0 = new int[n + 1];
        int[] v1 = new int[n + 1];
        int j = 0;
        if (0 <= n) {
            while (true) {
                v0[j] = j;
                if (j == n) {
                    break;
                }
                j++;
            }
        }
        int i3 = 1;
        if (1 <= m) {
            while (true) {
                v1[i] = i3;
                char char1 = s1.charAt(i3 - 1);
                int j2 = 1;
                if (1 <= n) {
                    while (true) {
                        int cost = char1 == s2.charAt(j2 + (-1)) ? i : i2;
                        int deletion = v0[j2] + i2;
                        int insertion = v1[j2 - 1] + i2;
                        int substitution = v0[j2 - 1] + cost;
                        v1[j2] = Math.min(Math.min(deletion, insertion), substitution);
                        if (j2 == n) {
                            break;
                        }
                        j2++;
                        i = 0;
                        i2 = 1;
                    }
                }
                int[] temp = v0;
                v0 = v1;
                v1 = temp;
                if (i3 == m) {
                    break;
                }
                i3++;
                i = 0;
                i2 = 1;
            }
        }
        return v0[n];
    }
}
