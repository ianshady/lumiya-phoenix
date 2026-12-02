package com.lumiyaviewer.lumiya.slproto.auth;

import kotlin.text.KtTextDefaults;

import kotlin.text.KtTextDefaults;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.util.Base64;
import com.lumiyaviewer.lumiya.Debug;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.UnrecoverableEntryException;
import java.security.cert.CertificateException;
import java.util.Arrays;
import java.util.Locale;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: MfaHashStore.kt */
/* JADX INFO: loaded from: classes9.dex */
@Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 \u00122\u00020\u0001:\u0001\u0012B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0011\b\u0016\u0012\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006¢\u0006\u0002\u0010\u0007J\u0018\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\tH\u0016J\b\u0010\f\u001a\u00020\rH\u0002J\"\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\n\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\t2\b\u0010\u0010\u001a\u0004\u0018\u00010\tH\u0016J\u0018\u0010\u0011\u001a\u00020\u000f2\u0006\u0010\n\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\tH\u0016R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/auth/MfaHashStore;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "prefs", "Landroid/content/SharedPreferences;", "(Landroid/content/SharedPreferences;)V", "get", "", "gridName", "loginName", "getOrCreateKey", "Ljavax/crypto/SecretKey;", "put", "", "mfaHash", "remove", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MfaHashStore {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int GCM_IV_BYTES = 12;
    private static final int GCM_TAG_BITS = 128;
    private static final String KEYSTORE = "AndroidKeyStore";
    private static final String KEY_ALIAS = "lumiya_mfa_hash";
    private static final String PREFS_NAME = "mfa_hashes";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private SharedPreferences prefs;

    @JvmStatic
    public static final String accountKey(String str, String str2) {
        return INSTANCE.accountKey(str, str2);
    }

    /* JADX INFO: compiled from: MfaHashStore.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0007\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001c\u0010\u000b\u001a\u00020\u00072\b\u0010\f\u001a\u0004\u0018\u00010\u00072\b\u0010\r\u001a\u0004\u0018\u00010\u0007H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/auth/MfaHashStore$Companion;", "", "()V", "GCM_IV_BYTES", "", "GCM_TAG_BITS", "KEYSTORE", "", "KEY_ALIAS", "PREFS_NAME", "TRANSFORMATION", "accountKey", "gridName", "loginName", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final String accountKey(String gridName, String loginName) {
            String name;
            if (loginName == null) {
                name = "";
            } else {
                String string = StringsKt.trim((CharSequence) loginName).toString();
                Locale US = Locale.US;
                Intrinsics.checkNotNullExpressionValue(US, "US");
                String lowerCase = string.toLowerCase(US);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                name = KtTextDefaults.replace$default(KtTextDefaults.replace$default(lowerCase, '.', ' ', false, 4, (Object) null), '_', ' ', false, 4, (Object) null);
            }
            String name2 = new Regex("\\s+").replace(name, " ");
            if (!KtTextDefaults.contains$default((CharSequence) name2, (CharSequence) " ", false, 2, (Object) null)) {
                name2 = name2 + " resident";
            }
            String grid = gridName != null ? gridName : "";
            try {
                MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
                Charset UTF_8 = StandardCharsets.UTF_8;
                Intrinsics.checkNotNullExpressionValue(UTF_8, "UTF_8");
                byte[] bytes = (grid + '\n' + name2).getBytes(UTF_8);
                Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
                byte[] digest = messageDigest.digest(bytes);
                StringBuilder hex = new StringBuilder();
                Intrinsics.checkNotNull(digest);
                for (byte b : digest) {
                    StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
                    String str = String.format(Locale.US, "%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
                    Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                    hex.append(str);
                }
                String string2 = hex.toString();
                Intrinsics.checkNotNull(string2);
                return string2;
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public MfaHashStore(Context context) {
        this(context.getApplicationContext().getSharedPreferences(PREFS_NAME, 0));
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public MfaHashStore(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    public String get(String gridName, String loginName) {
        String stored;
        Intrinsics.checkNotNullParameter(gridName, "gridName");
        Intrinsics.checkNotNullParameter(loginName, "loginName");
        SharedPreferences prefs = this.prefs;
        if (prefs == null || (stored = prefs.getString(INSTANCE.accountKey(gridName, loginName), null)) == null) {
            return "";
        }
        try {
            byte[] blob = Base64.decode(stored, 2);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(2, getOrCreateKey(), new GCMParameterSpec(128, blob, 0, 12));
            byte[] plain = cipher.doFinal(blob, 12, blob.length - 12);
            Intrinsics.checkNotNull(plain);
            Charset UTF_8 = StandardCharsets.UTF_8;
            Intrinsics.checkNotNullExpressionValue(UTF_8, "UTF_8");
            return new String(plain, UTF_8);
        } catch (Exception e) {
            Debug.Printf("MFA: stored hash unreadable, discarding: %s", e.getMessage());
            remove(gridName, loginName);
            return "";
        }
    }

    public void put(String gridName, String loginName, String mfaHash) {
        SharedPreferences prefs;
        Intrinsics.checkNotNullParameter(gridName, "gridName");
        Intrinsics.checkNotNullParameter(loginName, "loginName");
        String str = mfaHash;
        if ((str == null || str.length() == 0) || (prefs = this.prefs) == null) {
            return;
        }
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(1, getOrCreateKey());
            byte[] iv = cipher.getIV();
            Charset UTF_8 = StandardCharsets.UTF_8;
            Intrinsics.checkNotNullExpressionValue(UTF_8, "UTF_8");
            byte[] bytes = mfaHash.getBytes(UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            byte[] encrypted = cipher.doFinal(bytes);
            byte[] blob = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, blob, 0, iv.length);
            System.arraycopy(encrypted, 0, blob, iv.length, encrypted.length);
            prefs.edit().putString(INSTANCE.accountKey(gridName, loginName), Base64.encodeToString(blob, 2)).apply();
        } catch (Exception e) {
            Debug.Printf("MFA: cannot store hash (keystore unavailable): %s", e.getMessage());
        }
    }

    public void remove(String gridName, String loginName) {
        SharedPreferences.Editor editorEdit;
        SharedPreferences.Editor editorRemove;
        Intrinsics.checkNotNullParameter(gridName, "gridName");
        Intrinsics.checkNotNullParameter(loginName, "loginName");
        SharedPreferences sharedPreferences = this.prefs;
        if (sharedPreferences == null || (editorEdit = sharedPreferences.edit()) == null || (editorRemove = editorEdit.remove(INSTANCE.accountKey(gridName, loginName))) == null) {
            return;
        }
        editorRemove.apply();
    }

    private final SecretKey getOrCreateKey() throws NoSuchAlgorithmException, IOException, KeyStoreException, CertificateException, NoSuchProviderException, UnrecoverableEntryException, InvalidAlgorithmParameterException {
        KeyStore keyStore = KeyStore.getInstance(KEYSTORE);
        keyStore.load(null);
        KeyStore.Entry entry = keyStore.getEntry(KEY_ALIAS, null);
        if (!(entry instanceof KeyStore.SecretKeyEntry)) {
            KeyGenerator generator = KeyGenerator.getInstance("AES", KEYSTORE);
            generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS, 3).setBlockModes("GCM").setEncryptionPaddings("NoPadding").setKeySize(256).build());
            SecretKey secretKeyGenerateKey = generator.generateKey();
            Intrinsics.checkNotNullExpressionValue(secretKeyGenerateKey, "generateKey(...)");
            return secretKeyGenerateKey;
        }
        SecretKey secretKey = ((KeyStore.SecretKeyEntry) entry).getSecretKey();
        Intrinsics.checkNotNullExpressionValue(secretKey, "getSecretKey(...)");
        return secretKey;
    }
}
