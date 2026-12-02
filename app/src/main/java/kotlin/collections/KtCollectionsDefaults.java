package kotlin.collections;

import kotlin.jvm.functions.Function1;

/**
 * Bridge for Kotlin stdlib `$default` synthetic methods in the collections
 * facades, mirroring {@code kotlin.text.KtTextDefaults}: javac will not
 * resolve ACC_SYNTHETIC `$default` methods, so this same-package class
 * decodes the mask and calls the real stdlib functions.
 */
public final class KtCollectionsDefaults {
    private KtCollectionsDefaults() {
    }

    public static Object[] copyInto$default(Object[] src, Object[] dst, int dstOffset, int start, int end, int mask, Object marker) {
        if ((mask & 2) != 0) {
            dstOffset = 0;
        }
        if ((mask & 4) != 0) {
            start = 0;
        }
        if ((mask & 8) != 0) {
            end = src.length;
        }
        return ArraysKt___ArraysJvmKt.copyInto(src, dst, dstOffset, start, end);
    }

    public static byte[] copyInto$default(byte[] src, byte[] dst, int dstOffset, int start, int end, int mask, Object marker) {
        if ((mask & 2) != 0) {
            dstOffset = 0;
        }
        if ((mask & 4) != 0) {
            start = 0;
        }
        if ((mask & 8) != 0) {
            end = src.length;
        }
        return ArraysKt___ArraysJvmKt.copyInto(src, dst, dstOffset, start, end);
    }

    public static short[] copyInto$default(short[] src, short[] dst, int dstOffset, int start, int end, int mask, Object marker) {
        if ((mask & 2) != 0) {
            dstOffset = 0;
        }
        if ((mask & 4) != 0) {
            start = 0;
        }
        if ((mask & 8) != 0) {
            end = src.length;
        }
        return ArraysKt___ArraysJvmKt.copyInto(src, dst, dstOffset, start, end);
    }

    public static int[] copyInto$default(int[] src, int[] dst, int dstOffset, int start, int end, int mask, Object marker) {
        if ((mask & 2) != 0) {
            dstOffset = 0;
        }
        if ((mask & 4) != 0) {
            start = 0;
        }
        if ((mask & 8) != 0) {
            end = src.length;
        }
        return ArraysKt___ArraysJvmKt.copyInto(src, dst, dstOffset, start, end);
    }

    public static long[] copyInto$default(long[] src, long[] dst, int dstOffset, int start, int end, int mask, Object marker) {
        if ((mask & 2) != 0) {
            dstOffset = 0;
        }
        if ((mask & 4) != 0) {
            start = 0;
        }
        if ((mask & 8) != 0) {
            end = src.length;
        }
        return ArraysKt___ArraysJvmKt.copyInto(src, dst, dstOffset, start, end);
    }

    public static float[] copyInto$default(float[] src, float[] dst, int dstOffset, int start, int end, int mask, Object marker) {
        if ((mask & 2) != 0) {
            dstOffset = 0;
        }
        if ((mask & 4) != 0) {
            start = 0;
        }
        if ((mask & 8) != 0) {
            end = src.length;
        }
        return ArraysKt___ArraysJvmKt.copyInto(src, dst, dstOffset, start, end);
    }

    public static double[] copyInto$default(double[] src, double[] dst, int dstOffset, int start, int end, int mask, Object marker) {
        if ((mask & 2) != 0) {
            dstOffset = 0;
        }
        if ((mask & 4) != 0) {
            start = 0;
        }
        if ((mask & 8) != 0) {
            end = src.length;
        }
        return ArraysKt___ArraysJvmKt.copyInto(src, dst, dstOffset, start, end);
    }

    public static boolean[] copyInto$default(boolean[] src, boolean[] dst, int dstOffset, int start, int end, int mask, Object marker) {
        if ((mask & 2) != 0) {
            dstOffset = 0;
        }
        if ((mask & 4) != 0) {
            start = 0;
        }
        if ((mask & 8) != 0) {
            end = src.length;
        }
        return ArraysKt___ArraysJvmKt.copyInto(src, dst, dstOffset, start, end);
    }

    public static char[] copyInto$default(char[] src, char[] dst, int dstOffset, int start, int end, int mask, Object marker) {
        if ((mask & 2) != 0) {
            dstOffset = 0;
        }
        if ((mask & 4) != 0) {
            start = 0;
        }
        if ((mask & 8) != 0) {
            end = src.length;
        }
        return ArraysKt___ArraysJvmKt.copyInto(src, dst, dstOffset, start, end);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static String joinToString$default(Iterable iterable, CharSequence separator, CharSequence prefix, CharSequence postfix, int limit, CharSequence truncated, Function1 transform, int mask, Object marker) {
        if ((mask & 1) != 0) {
            separator = ", ";
        }
        if ((mask & 2) != 0) {
            prefix = "";
        }
        if ((mask & 4) != 0) {
            postfix = "";
        }
        if ((mask & 8) != 0) {
            limit = -1;
        }
        if ((mask & 16) != 0) {
            truncated = "...";
        }
        if ((mask & 32) != 0) {
            transform = null;
        }
        return CollectionsKt___CollectionsKt.joinToString(iterable, separator, prefix, postfix, limit, truncated, transform);
    }
}
