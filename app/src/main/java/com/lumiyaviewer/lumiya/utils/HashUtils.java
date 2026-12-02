package com.lumiyaviewer.lumiya.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.Charsets;

/* JADX INFO: compiled from: HashUtils.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u0006H\u0007R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/HashUtils;", "", "()V", "md5Instance", "Ljava/security/MessageDigest;", "MD5_Hash", "", "str", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class HashUtils {
    public static final HashUtils INSTANCE = new HashUtils();
    private static volatile MessageDigest md5Instance;

    private HashUtils() {
    }

    @JvmStatic
    public static final String MD5_Hash(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        try {
            MessageDigest it = md5Instance;
            if (it == null) {
                it = MessageDigest.getInstance("MD5");
                md5Instance = it;
            }
            byte[] bytes = str.getBytes(Charsets.UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            it.update(bytes);
            byte[] bytes2 = it.digest();
            StringBuilder sb = new StringBuilder();
            Intrinsics.checkNotNull(bytes2);
            for (byte b : bytes2) {
                StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
                String str2 = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
                Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
                sb.append(str2);
            }
            String string = sb.toString();
            Intrinsics.checkNotNull(string);
            return string;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
