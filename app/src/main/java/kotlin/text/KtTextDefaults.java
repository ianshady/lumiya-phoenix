package kotlin.text;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Bridge for Kotlin stdlib `$default` synthetic methods.
 *
 * javac will not resolve ACC_SYNTHETIC `$default` methods on classpath
 * classes, and the real implementations live in package-private classes
 * (StringsKt__StringsKt / StringsKt__StringsJVMKt). This class sits in the
 * same package, decodes the `$default` mask the way the synthetic method
 * would, and calls the real (non-synthetic) stdlib functions.
 */
public final class KtTextDefaults {
    private KtTextDefaults() {
    }

    public static boolean startsWith$default(CharSequence cs, char c, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 2) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.startsWith(cs, c, ignoreCase);
    }

    public static boolean startsWith$default(CharSequence cs, CharSequence prefix, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 2) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.startsWith(cs, prefix, ignoreCase);
    }

    public static boolean startsWith$default(CharSequence cs, CharSequence prefix, int startIndex, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 4) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.startsWith(cs, prefix, startIndex, ignoreCase);
    }

    public static boolean startsWith$default(String s, String prefix, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 2) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.startsWith((CharSequence) s, (CharSequence) prefix, ignoreCase);
    }

    public static boolean startsWith$default(String s, String prefix, int startIndex, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 4) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.startsWith((CharSequence) s, (CharSequence) prefix, startIndex, ignoreCase);
    }

    public static boolean endsWith$default(CharSequence cs, char c, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 2) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.endsWith(cs, c, ignoreCase);
    }

    public static boolean endsWith$default(CharSequence cs, CharSequence suffix, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 2) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.endsWith(cs, suffix, ignoreCase);
    }

    public static boolean endsWith$default(String s, String suffix, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 2) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.endsWith((CharSequence) s, (CharSequence) suffix, ignoreCase);
    }

    public static boolean contains$default(CharSequence cs, char c, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 2) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.contains(cs, c, ignoreCase);
    }

    public static boolean contains$default(CharSequence cs, CharSequence seq, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 2) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.contains(cs, seq, ignoreCase);
    }

    public static int indexOf$default(CharSequence cs, char c, int startIndex, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 2) != 0) {
            startIndex = 0;
        }
        if ((mask & 4) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.indexOf(cs, c, startIndex, ignoreCase);
    }

    public static int indexOf$default(CharSequence cs, String str, int startIndex, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 2) != 0) {
            startIndex = 0;
        }
        if ((mask & 4) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.indexOf(cs, str, startIndex, ignoreCase);
    }

    public static int lastIndexOf$default(CharSequence cs, char c, int startIndex, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 2) != 0) {
            startIndex = cs.length() - 1;
        }
        if ((mask & 4) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.lastIndexOf(cs, c, startIndex, ignoreCase);
    }

    public static int lastIndexOf$default(CharSequence cs, String str, int startIndex, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 2) != 0) {
            startIndex = cs.length() - 1;
        }
        if ((mask & 4) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsKt.lastIndexOf(cs, str, startIndex, ignoreCase);
    }

    public static boolean equals$default(String a, String b, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 2) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsJVMKt.equals(a, b, ignoreCase);
    }

    public static String replace$default(String s, char oldChar, char newChar, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 4) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsJVMKt.replace(s, oldChar, newChar, ignoreCase);
    }

    public static String replace$default(String s, String oldValue, String newValue, boolean ignoreCase, int mask, Object marker) {
        if ((mask & 4) != 0) {
            ignoreCase = false;
        }
        return StringsKt__StringsJVMKt.replace(s, oldValue, newValue, ignoreCase);
    }

    public static List<String> split$default(CharSequence cs, char[] delimiters, boolean ignoreCase, int limit, int mask, Object marker) {
        if ((mask & 2) != 0) {
            ignoreCase = false;
        }
        if ((mask & 4) != 0) {
            limit = 0;
        }
        return StringsKt__StringsKt.split(cs, delimiters, ignoreCase, limit);
    }

    public static List<String> split$default(CharSequence cs, String[] delimiters, boolean ignoreCase, int limit, int mask, Object marker) {
        if ((mask & 2) != 0) {
            ignoreCase = false;
        }
        if ((mask & 4) != 0) {
            limit = 0;
        }
        return StringsKt__StringsKt.split(cs, delimiters, ignoreCase, limit);
    }

    public static List<String> split$default(CharSequence cs, Pattern pattern, int limit, int mask, Object marker) {
        if ((mask & 2) != 0) {
            limit = 0;
        }
        return StringsKt__StringsJVMKt.split(cs, pattern, limit);
    }
}
