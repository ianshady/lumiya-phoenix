package com.lumiyaviewer.lumiya.base64;

import com.google.common.base.Ascii;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: Base64.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0019\n\u0000\n\u0002\u0010\u0015\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0004\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\t\u001a\u00020\bH\u0007J\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b2\b\u0010\n\u001a\u0004\u0018\u00010\u0004H\u0007J\u0014\u0010\u0007\u001a\u0004\u0018\u00010\b2\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0007J\u0010\u0010\r\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\bH\u0007J\u0010\u0010\r\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\u0004H\u0007J\u0010\u0010\r\u001a\u00020\b2\u0006\u0010\u000b\u001a\u00020\fH\u0007J\u001a\u0010\u000e\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0007J\u001a\u0010\u0011\u001a\u00020\u00042\b\u0010\u0012\u001a\u0004\u0018\u00010\b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0007J\u001a\u0010\u0013\u001a\u00020\f2\b\u0010\u0012\u001a\u0004\u0018\u00010\b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0007R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/base64/Base64;", "", "()V", "CA", "", "IA", "", "decode", "", "bytes2", "chars", "str", "", "decodeFast", "encodeToByte", "lineSep", "", "encodeToChar", "bytes", "encodeToString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class Base64 {
    public static final char[] CA;
    public static final int[] IA;
    public static final Base64 INSTANCE = new Base64();

    private Base64() {
    }

    static {
        char[] charArray = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".toCharArray();
        Intrinsics.checkNotNullExpressionValue(charArray, "toCharArray(...)");
        CA = charArray;
        int[] ia = new int[256];
        Arrays.fill(ia, -1);
        int length = CA.length;
        for (int i = 0; i < length; i++) {
            ia[CA[i]] = i;
        }
        ia[61] = 0;
        IA = ia;
    }

    @JvmStatic
    public static final byte[] decode(String str) {
        int length = str != null ? str.length() : 0;
        if (length == 0) {
            return new byte[0];
        }
        Intrinsics.checkNotNull(str);
        int illegals = 0;
        for (int j = 0; j < length; j++) {
            if (IA[str.charAt(j)] < 0) {
                illegals++;
            }
        }
        int j2 = length - illegals;
        int i = 4;
        if (j2 % 4 != 0) {
            return null;
        }
        int end = length;
        int padCount = 0;
        while (end > 1) {
            end--;
            if (IA[str.charAt(end)] > 0) {
                break;
            }
            if (str.charAt(end) == '=') {
                padCount++;
            }
        }
        int outLen = (((length - illegals) * 6) >> 3) - padCount;
        byte[] bytes = new byte[outLen];
        int d = 0;
        int s = 0;
        while (d < outLen) {
            int i8 = 0;
            int sPos = s;
            int j3 = 0;
            while (j3 < i) {
                int nextS = sPos + 1;
                int v = IA[str.charAt(sPos)];
                if (v < 0) {
                    j3--;
                } else {
                    i8 |= v << (18 - (j3 * 6));
                }
                j3++;
                sPos = nextS;
            }
            int dPos = d + 1;
            bytes[d] = (byte) (i8 >> 16);
            if (dPos < outLen) {
                int dPos2 = dPos + 1;
                bytes[dPos] = (byte) (i8 >> 8);
                if (dPos2 < outLen) {
                    dPos = dPos2 + 1;
                    bytes[dPos2] = (byte) i8;
                } else {
                    dPos = dPos2;
                }
            }
            d = dPos;
            s = sPos;
            i = 4;
        }
        return bytes;
    }

    @JvmStatic
    public static final byte[] decode(byte[] bytes2) {
        Intrinsics.checkNotNullParameter(bytes2, "bytes2");
        int length = bytes2.length;
        int illegals = 0;
        for (byte b : bytes2) {
            if (IA[b & 255] < 0) {
                illegals++;
            }
        }
        int v = 4;
        if ((length - illegals) % 4 != 0) {
            return null;
        }
        int end = length;
        int padCount = 0;
        while (end > 1) {
            end--;
            if (IA[bytes2[end] & 255] > 0) {
                break;
            }
            if (bytes2[end] == 61) {
                padCount++;
            }
        }
        int outLen = (((length - illegals) * 6) >> 3) - padCount;
        byte[] bytes = new byte[outLen];
        int d = 0;
        int s = 0;
        while (d < outLen) {
            int i7 = 0;
            int sPos = s;
            int j = 0;
            while (j < v) {
                int nextS = sPos + 1;
                int v2 = IA[bytes2[sPos] & 255];
                if (v2 < 0) {
                    j--;
                } else {
                    i7 |= v2 << (18 - (j * 6));
                }
                j++;
                sPos = nextS;
                v = 4;
            }
            int dPos = d + 1;
            bytes[d] = (byte) (i7 >> 16);
            if (dPos < outLen) {
                int dPos2 = dPos + 1;
                bytes[dPos] = (byte) (i7 >> 8);
                if (dPos2 < outLen) {
                    dPos = dPos2 + 1;
                    bytes[dPos2] = (byte) i7;
                } else {
                    dPos = dPos2;
                }
            }
            d = dPos;
            s = sPos;
            v = 4;
        }
        return bytes;
    }

    @JvmStatic
    public static final byte[] decode(char[] chars) {
        int length = chars != null ? chars.length : 0;
        if (length == 0) {
            return new byte[0];
        }
        Intrinsics.checkNotNull(chars);
        int illegals = 0;
        for (int j = 0; j < length; j++) {
            if (IA[chars[j]] < 0) {
                illegals++;
            }
        }
        int j2 = length - illegals;
        int i = 4;
        if (j2 % 4 != 0) {
            return null;
        }
        int end = length;
        int padCount = 0;
        while (end > 1) {
            end--;
            if (IA[chars[end]] > 0) {
                break;
            }
            if (chars[end] == '=') {
                padCount++;
            }
        }
        int outLen = (((length - illegals) * 6) >> 3) - padCount;
        byte[] bytes = new byte[outLen];
        int d = 0;
        int s = 0;
        while (d < outLen) {
            int i8 = 0;
            int sPos = s;
            int j3 = 0;
            while (j3 < i) {
                int nextS = sPos + 1;
                int v = IA[chars[sPos]];
                if (v < 0) {
                    j3--;
                } else {
                    i8 |= v << (18 - (j3 * 6));
                }
                j3++;
                sPos = nextS;
            }
            int dPos = d + 1;
            bytes[d] = (byte) (i8 >> 16);
            if (dPos < outLen) {
                int dPos2 = dPos + 1;
                bytes[dPos] = (byte) (i8 >> 8);
                if (dPos2 < outLen) {
                    dPos = dPos2 + 1;
                    bytes[dPos2] = (byte) i8;
                } else {
                    dPos = dPos2;
                }
            }
            d = dPos;
            s = sPos;
            i = 4;
        }
        return bytes;
    }

    @JvmStatic
    public static final byte[] decodeFast(String str) {
        int pad;
        Intrinsics.checkNotNullParameter(str, "str");
        int length = str.length();
        int sepCnt = 0;
        if (length == 0) {
            return new byte[0];
        }
        int last = length - 1;
        int sIx = 0;
        while (sIx < last && IA[str.charAt(sIx) & 255] < 0) {
            sIx++;
        }
        int eIx = last;
        while (eIx > 0 && IA[str.charAt(eIx) & 255] < 0) {
            eIx--;
        }
        if (str.charAt(eIx) != '=') {
            pad = 0;
        } else {
            pad = str.charAt(eIx + (-1)) != '=' ? 1 : 2;
        }
        int cCnt = (eIx - sIx) + 1;
        if (length > 76) {
            sepCnt = str.charAt(76) == '\r' ? cCnt / 78 : 0;
            sepCnt <<= 1;
        }
        int len = (((cCnt - sepCnt) * 6) >> 3) - pad;
        byte[] bytes = new byte[len];
        int eLen = (len / 3) * 3;
        int s = sIx;
        int d = 0;
        int cc = 0;
        while (d < eLen) {
            int s0 = s + 1;
            int s1 = s0 + 1;
            int i14 = (IA[str.charAt(s)] << 18) | (IA[str.charAt(s0)] << 12);
            length = length;
            int length2 = s1 + 1;
            int i16 = (IA[str.charAt(s1)] << 6) | i14;
            s = length2 + 1;
            int s2 = i16 | IA[str.charAt(length2)];
            last = last;
            bytes[d] = (byte) (s2 >> 16);
            sIx = sIx;
            int sIx2 = s2 >> 8;
            bytes[d + 1] = (byte) sIx2;
            bytes[d + 2] = (byte) s2;
            d += 3;
            if (sepCnt > 0 && (cc = cc + 1) == 19) {
                s += 2;
                cc = 0;
            }
        }
        if (d < len) {
            int i20 = 0;
            int shift = 0;
            for (int sp = s; sp <= eIx - pad; sp++) {
                i20 |= IA[str.charAt(sp)] << (18 - (shift * 6));
                shift++;
            }
            int bitShift = 16;
            for (int j = d; j < len; j++) {
                bytes[j] = (byte) (i20 >> bitShift);
                bitShift -= 8;
            }
        }
        return bytes;
    }

    @JvmStatic
    public static final byte[] decodeFast(byte[] bytes2) {
        int pad;
        Intrinsics.checkNotNullParameter(bytes2, "bytes2");
        int length = bytes2.length;
        int sepCnt = 0;
        if (length == 0) {
            return new byte[0];
        }
        int last = length - 1;
        int sIx = 0;
        while (sIx < last && IA[bytes2[sIx] & 255] < 0) {
            sIx++;
        }
        int eIx = last;
        while (eIx > 0 && IA[bytes2[eIx] & 255] < 0) {
            eIx--;
        }
        if (bytes2[eIx] != 61) {
            pad = 0;
        } else {
            pad = bytes2[eIx + (-1)] != 61 ? 1 : 2;
        }
        int cCnt = (eIx - sIx) + 1;
        if (length > 76) {
            sepCnt = bytes2[76] == 13 ? cCnt / 78 : 0;
            sepCnt <<= 1;
        }
        int len = (((cCnt - sepCnt) * 6) >> 3) - pad;
        byte[] bytes = new byte[len];
        int eLen = (len / 3) * 3;
        int s = sIx;
        int d = 0;
        int cc = 0;
        while (d < eLen) {
            int s0 = s + 1;
            int s1 = s0 + 1;
            int i14 = (IA[bytes2[s]] << 18) | (IA[bytes2[s0]] << 12);
            int s2 = s1 + 1;
            int i16 = (IA[bytes2[s1]] << 6) | i14;
            s = s2 + 1;
            length = length;
            int length2 = i16 | IA[bytes2[s2]];
            last = last;
            bytes[d] = (byte) (length2 >> 16);
            sIx = sIx;
            int sIx2 = length2 >> 8;
            bytes[d + 1] = (byte) sIx2;
            bytes[d + 2] = (byte) length2;
            d += 3;
            if (sepCnt > 0 && (cc = cc + 1) == 19) {
                s += 2;
                cc = 0;
            }
        }
        if (d < len) {
            int i20 = 0;
            int shift = 0;
            for (int sp = s; sp <= eIx - pad; sp++) {
                i20 |= IA[bytes2[sp]] << (18 - (shift * 6));
                shift++;
            }
            int bitShift = 16;
            for (int j = d; j < len; j++) {
                bytes[j] = (byte) (i20 >> bitShift);
                bitShift -= 8;
            }
        }
        return bytes;
    }

    @JvmStatic
    public static final byte[] decodeFast(char[] chars) {
        int pad;
        Intrinsics.checkNotNullParameter(chars, "chars");
        int length = chars.length;
        int sepCnt = 0;
        if (length == 0) {
            return new byte[0];
        }
        int last = length - 1;
        int sIx = 0;
        while (sIx < last && IA[chars[sIx]] < 0) {
            sIx++;
        }
        int eIx = last;
        while (eIx > 0 && IA[chars[eIx]] < 0) {
            eIx--;
        }
        if (chars[eIx] != '=') {
            pad = 0;
        } else {
            pad = chars[eIx + (-1)] != '=' ? 1 : 2;
        }
        int cCnt = (eIx - sIx) + 1;
        if (length > 76) {
            sepCnt = chars[76] == '\r' ? cCnt / 78 : 0;
            sepCnt <<= 1;
        }
        int len = (((cCnt - sepCnt) * 6) >> 3) - pad;
        byte[] bytes = new byte[len];
        int eLen = (len / 3) * 3;
        int s = sIx;
        int d = 0;
        int cc = 0;
        while (d < eLen) {
            int s0 = s + 1;
            int s1 = s0 + 1;
            int i14 = (IA[chars[s]] << 18) | (IA[chars[s0]] << 12);
            int s2 = s1 + 1;
            int i16 = (IA[chars[s1]] << 6) | i14;
            s = s2 + 1;
            length = length;
            int length2 = i16 | IA[chars[s2]];
            last = last;
            bytes[d] = (byte) (length2 >> 16);
            sIx = sIx;
            int sIx2 = length2 >> 8;
            bytes[d + 1] = (byte) sIx2;
            bytes[d + 2] = (byte) length2;
            d += 3;
            if (sepCnt > 0 && (cc = cc + 1) == 19) {
                s += 2;
                cc = 0;
            }
        }
        if (d < len) {
            int i20 = 0;
            int shift = 0;
            for (int sp = s; sp <= eIx - pad; sp++) {
                i20 |= IA[chars[sp]] << (18 - (shift * 6));
                shift++;
            }
            int bitShift = 16;
            for (int j = d; j < len; j++) {
                bytes[j] = (byte) (i20 >> bitShift);
                bitShift -= 8;
            }
        }
        return bytes;
    }

    @JvmStatic
    public static final byte[] encodeToByte(byte[] bytes2, boolean lineSep) {
        int length = bytes2 != null ? bytes2.length : 0;
        if (length == 0) {
            return new byte[0];
        }
        Intrinsics.checkNotNull(bytes2);
        int eLen = (length / 3) * 3;
        int cCnt = (((length - 1) / 3) + 1) << 2;
        int dLen = (!lineSep ? 0 : ((cCnt - 1) / 76) << 1) + cCnt;
        byte[] out = new byte[dLen];
        int s = 0;
        int d = 0;
        int cc = 0;
        while (s < eLen) {
            int s0 = s + 1;
            int s1 = s0 + 1;
            int i9 = ((bytes2[s] & 255) << 16) | ((bytes2[s0] & 255) << 8);
            s = s1 + 1;
            int i10 = (bytes2[s1] & 255) | i9;
            out[d] = (byte) CA[(i10 >>> 18) & 63];
            out[d + 1] = (byte) CA[(i10 >>> 12) & 63];
            out[d + 2] = (byte) CA[(i10 >>> 6) & 63];
            out[d + 3] = (byte) CA[i10 & 63];
            d += 4;
            if (lineSep) {
                cc++;
                if (cc == 19 && d < dLen - 2) {
                    out[d] = Ascii.CR;
                    out[d + 1] = 10;
                    d += 2;
                    cc = 0;
                }
            }
        }
        int left = length - eLen;
        if (left > 0) {
            int i16 = ((bytes2[eLen] & 255) << 10) | (left == 2 ? (bytes2[length - 1] & 255) << 2 : 0);
            out[dLen - 4] = (byte) CA[i16 >> 12];
            out[dLen - 3] = (byte) CA[(i16 >>> 6) & 63];
            out[dLen - 2] = left != 2 ? (byte) 61 : (byte) CA[i16 & 63];
            out[dLen - 1] = kotlin.io.encoding.Base64.padSymbol;
        }
        return out;
    }

    @JvmStatic
    public static final char[] encodeToChar(byte[] bytes, boolean lineSep) {
        int length = bytes != null ? bytes.length : 0;
        if (length == 0) {
            return new char[0];
        }
        Intrinsics.checkNotNull(bytes);
        int eLen = (length / 3) * 3;
        int cCnt = (((length - 1) / 3) + 1) << 2;
        int dLen = (!lineSep ? 0 : ((cCnt - 1) / 76) << 1) + cCnt;
        char[] out = new char[dLen];
        int s = 0;
        int d = 0;
        int cc = 0;
        while (s < eLen) {
            int s0 = s + 1;
            int s1 = s0 + 1;
            int i9 = ((bytes[s] & 255) << 16) | ((bytes[s0] & 255) << 8);
            s = s1 + 1;
            int i10 = (bytes[s1] & 255) | i9;
            out[d] = CA[(i10 >>> 18) & 63];
            out[d + 1] = CA[(i10 >>> 12) & 63];
            out[d + 2] = CA[(i10 >>> 6) & 63];
            out[d + 3] = CA[i10 & 63];
            d += 4;
            if (lineSep) {
                cc++;
                if (cc == 19 && d < dLen - 2) {
                    out[d] = '\r';
                    out[d + 1] = '\n';
                    d += 2;
                    cc = 0;
                }
            }
        }
        int left = length - eLen;
        if (left > 0) {
            int i16 = ((bytes[eLen] & 255) << 10) | (left == 2 ? (bytes[length - 1] & 255) << 2 : 0);
            out[dLen - 4] = CA[i16 >> 12];
            out[dLen - 3] = CA[(i16 >>> 6) & 63];
            out[dLen - 2] = left != 2 ? '=' : CA[i16 & 63];
            out[dLen - 1] = '=';
        }
        return out;
    }

    @JvmStatic
    public static final String encodeToString(byte[] bytes, boolean lineSep) {
        return new String(encodeToChar(bytes, lineSep));
    }
}
