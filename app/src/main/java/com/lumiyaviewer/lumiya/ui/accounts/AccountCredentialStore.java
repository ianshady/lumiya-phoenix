package com.lumiyaviewer.lumiya.ui.accounts;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.util.Base64;
import androidx.preference.PreferenceManager;
import com.lumiyaviewer.lumiya.Debug;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * BUILD 9.71 (credential security): saved account
 * credentials (login name + password-equivalent hash +
 * grid) encrypted at rest with an AndroidKeyStore
 * AES-256-GCM key, in their own preferences file
 * (account_credentials.xml, excluded from backup).
 * Previously the hash sat in plaintext in two duplicate
 * SharedPreferences files, both Auto-Backed-up.
 *
 * Migration is commit-then-delete: the encrypted blob is
 * committed and decrypt-verified before any legacy
 * plaintext key is removed. Any failure leaves legacy
 * untouched and retries next launch. An unreadable blob
 * is never auto-deleted; a replacement quarantines it.
 */
public final class AccountCredentialStore {

    public static final String PREFS_NAME = "account_credentials";
    static final String KEY_BLOB = "accounts_v1";
    private static final String KEY_ALIAS =
            "lumiya_account_credentials_v1";
    private static final String AAD =
            "lumiya.account-credentials.v1";
    private static final Object LOCK = new Object();
    private static final Pattern LEGACY_KEY = Pattern.compile(
            "^account_(\\d+)_(login_name|pwd_hash|grid)$");

    public interface KeyProvider {
        SecretKey encryptKey() throws Exception;
        /** Existing key only; null if absent (fail closed). */
        SecretKey decryptKey() throws Exception;
    }

    public static final class Entry {
        public final String login;
        public final String pwdHash;
        public final String grid;
        public Entry(String login, String pwdHash, String grid) {
            this.login = login == null ? "" : login;
            this.pwdHash = pwdHash == null ? "" : pwdHash;
            this.grid = grid == null ? "" : grid;
        }
        @Override public boolean equals(Object o) {
            if (!(o instanceof Entry)) return false;
            Entry e = (Entry) o;
            return login.equals(e.login)
                    && pwdHash.equals(e.pwdHash)
                    && grid.equals(e.grid);
        }
        @Override public int hashCode() {
            return login.hashCode() * 31 + pwdHash.hashCode();
        }
    }

    private final SharedPreferences prefs;
    private final KeyProvider keys;

    public AccountCredentialStore(Context context) {
        this(context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
                new AndroidKeyStoreProvider());
    }

    public AccountCredentialStore(SharedPreferences prefs,
            KeyProvider keys) {
        this.prefs = prefs;
        this.keys = keys;
    }

    /* ---------- serialize / crypto ---------- */

    static String serialize(List<Entry> entries) throws Exception {
        JSONArray arr = new JSONArray();
        for (Entry e : entries) {
            JSONObject o = new JSONObject();
            o.put("login", e.login);
            o.put("pwd_hash", e.pwdHash);
            o.put("grid", e.grid);
            arr.put(o);
        }
        return arr.toString();
    }

    static List<Entry> parse(String json) throws Exception {
        JSONArray arr = new JSONArray(json);
        List<Entry> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            out.add(new Entry(o.optString("login", ""),
                    o.optString("pwd_hash", ""),
                    o.optString("grid", "")));
        }
        return out;
    }

    private String encrypt(List<Entry> entries) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, keys.encryptKey());
        cipher.updateAAD(AAD.getBytes(StandardCharsets.UTF_8));
        byte[] iv = cipher.getIV();
        byte[] ct = cipher.doFinal(serialize(entries)
                .getBytes(StandardCharsets.UTF_8));
        byte[] blob = new byte[iv.length + ct.length];
        System.arraycopy(iv, 0, blob, 0, iv.length);
        System.arraycopy(ct, 0, blob, iv.length, ct.length);
        return "v1:" + Base64.encodeToString(blob, Base64.NO_WRAP);
    }

    private List<Entry> decrypt(String stored) throws Exception {
        if (stored == null || !stored.startsWith("v1:")) {
            throw new IllegalStateException("bad blob version");
        }
        SecretKey key = keys.decryptKey();
        if (key == null) {
            throw new IllegalStateException("key absent");
        }
        byte[] blob = Base64.decode(stored.substring(3),
                Base64.NO_WRAP);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key,
                new GCMParameterSpec(128, blob, 0, 12));
        cipher.updateAAD(AAD.getBytes(StandardCharsets.UTF_8));
        byte[] plain = cipher.doFinal(blob, 12, blob.length - 12);
        return parse(new String(plain, StandardCharsets.UTF_8));
    }

    /** Decrypted entries, empty list if no blob, null if
     *  a blob exists but is unreadable (never deleted). */
    public List<Entry> load() {
        String stored = prefs.getString(KEY_BLOB, null);
        if (stored == null) {
            return new ArrayList<>();
        }
        try {
            return decrypt(stored);
        } catch (Exception e) {
            Debug.Printf("Credentials: stored blob unreadable (%s)",
                    e.getClass().getSimpleName());
            return null;
        }
    }

    public boolean hasBlob() {
        return prefs.contains(KEY_BLOB);
    }

    /** Commit-encrypted save. Returns false on any
     *  failure; never falls back to plaintext. An
     *  unreadable existing blob is quarantined in the
     *  same commit, not deleted. */
    public boolean save(List<Entry> entries) {
        synchronized (LOCK) {
            try {
                String blob = encrypt(entries);
                SharedPreferences.Editor ed = prefs.edit();
                String existing = prefs.getString(KEY_BLOB, null);
                if (existing != null) {
                    try {
                        decrypt(existing);
                    } catch (Exception unreadable) {
                        ed.putString(KEY_BLOB + "_quarantine_"
                                + System.currentTimeMillis(), existing);
                    }
                }
                ed.putString(KEY_BLOB, blob);
                if (!ed.commit()) {
                    return false;
                }
                List<Entry> back = decrypt(
                        prefs.getString(KEY_BLOB, null));
                return entries.equals(back);
            } catch (Exception e) {
                Debug.Printf("Credentials: save failed (%s)",
                        e.getClass().getSimpleName());
                return false;
            }
        }
    }

    /* ---------- migration ---------- */

    public static void migrate(Context context) {
        Context app = context.getApplicationContext();
        try {
            migrate(PreferenceManager
                            .getDefaultSharedPreferences(app),
                    app.getSharedPreferences("LoginActivity",
                            Context.MODE_PRIVATE),
                    new AccountCredentialStore(app));
        } catch (Exception e) {
            Debug.Printf("Credentials: migration deferred (%s)",
                    e.getClass().getSimpleName());
        }
    }

    /** Idempotent. Returns true when legacy plaintext is
     *  gone (or never existed). */
    static boolean migrate(SharedPreferences def,
            SharedPreferences loginPrefs,
            AccountCredentialStore store) {
        synchronized (LOCK) {
            Map<String, ?> all = def.getAll();
            List<String> legacyKeys = new ArrayList<>();
            TreeMap<Integer, Entry> byIndex = new TreeMap<>();
            Map<Integer, String[]> parts = new TreeMap<>();
            for (Map.Entry<String, ?> e : all.entrySet()) {
                Matcher m = LEGACY_KEY.matcher(e.getKey());
                if (m.matches()) {
                    legacyKeys.add(e.getKey());
                    int idx = Integer.parseInt(m.group(1));
                    String[] p = parts.get(idx);
                    if (p == null) {
                        p = new String[]{"", "", ""};
                        parts.put(idx, p);
                    }
                    String v = e.getValue() instanceof String
                            ? (String) e.getValue() : "";
                    if ("login_name".equals(m.group(2))) p[0] = v;
                    else if ("pwd_hash".equals(m.group(2))) p[1] = v;
                    else p[2] = v;
                }
            }
            boolean hasCount = all.containsKey("accounts_count");
            Object countObj = all.get("accounts_count");
            int count = countObj instanceof Number
                    ? ((Number) countObj).intValue() : -1;
            boolean hasLegacy = hasCount || !legacyKeys.isEmpty();
            String dupHash = str(loginPrefs, "password");
            boolean hasDup = !dupHash.isEmpty();
            if (!hasLegacy && !hasDup) {
                if (!store.hasBlob()) {
                    // Marker blob so migration does not re-run;
                    // fresh installs included.
                    return store.save(new ArrayList<Entry>());
                }
                return true;
            }
            // Authoritative list: indices 0..count-1 in
            // order; orphans beyond count are deleted, not
            // resurrected. No count: contiguous from 0.
            List<Entry> entries = new ArrayList<>();
            if (count >= 0) {
                for (int i = 0; i < count; i++) {
                    String[] p = parts.get(i);
                    if (p != null) {
                        entries.add(new Entry(p[0], p[1],
                                validGrid(p[2])));
                    }
                }
            } else {
                for (int i = 0; parts.containsKey(i); i++) {
                    String[] p = parts.get(i);
                    entries.add(new Entry(p[0], p[1],
                            validGrid(p[2])));
                }
            }
            // Duplicate rescue only where authoritative
            // list lacks a hash for that login+grid.
            if (hasDup
                    && loginPrefs.getBoolean("save_password", true)
                    && !def.getBoolean("noSaveUserName", false)) {
                String dupLogin = str(loginPrefs, "login");
                String dupGrid = validGrid(
                        str(loginPrefs, "selected_grid"));
                if (!dupLogin.isEmpty()) {
                    boolean covered = false;
                    for (Entry e : entries) {
                        if (e.login.equals(dupLogin)
                                && e.grid.equals(dupGrid)
                                && !e.pwdHash.isEmpty()) {
                            covered = true;
                            break;
                        }
                    }
                    if (!covered) {
                        boolean filled = false;
                        for (int i = 0; i < entries.size(); i++) {
                            Entry e = entries.get(i);
                            if (e.login.equals(dupLogin)
                                    && e.grid.equals(dupGrid)) {
                                entries.set(i, new Entry(e.login,
                                        dupHash, e.grid));
                                filled = true;
                                break;
                            }
                        }
                        if (!filled) {
                            entries.add(new Entry(dupLogin,
                                    dupHash, dupGrid));
                        }
                    }
                }
            }
            // If a readable blob already equals the legacy
            // snapshot, just delete legacy. Otherwise the
            // legacy snapshot is newer: re-encrypt wholesale.
            List<Entry> existing = store.hasBlob()
                    ? store.load() : null;
            if (existing == null || !existing.equals(entries)) {
                if (!store.save(entries)) {
                    return false; // legacy untouched, retry later
                }
            }
            // Commit verified inside save(); now delete
            // every legacy credential key, orphans included.
            SharedPreferences.Editor ed = def.edit();
            ed.remove("accounts_count");
            for (String k : legacyKeys) {
                ed.remove(k);
            }
            boolean okDef = ed.commit();
            boolean okLogin = loginPrefs.edit()
                    .remove("password").commit();
            Debug.Printf("Credentials: migrated %d accounts",
                    entries.size());
            return okDef && okLogin;
        }
    }

    private static String str(SharedPreferences p, String key) {
        try {
            String v = p.getString(key, "");
            return v == null ? "" : v;
        } catch (ClassCastException e) {
            return "";
        }
    }

    private static String validGrid(String grid) {
        if (grid == null || grid.isEmpty()
                || "null".equals(grid)) {
            return "";
        }
        try {
            return UUID.fromString(grid).toString();
        } catch (Exception e) {
            return "";
        }
    }

    private static final class AndroidKeyStoreProvider
            implements KeyProvider {
        @Override public SecretKey encryptKey() throws Exception {
            SecretKey existing = decryptKey();
            if (existing != null) {
                return existing;
            }
            KeyGenerator gen = KeyGenerator.getInstance(
                    "AES", "AndroidKeyStore");
            gen.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                    android.security.keystore.KeyProperties
                            .PURPOSE_ENCRYPT
                    | android.security.keystore.KeyProperties
                            .PURPOSE_DECRYPT)
                    .setBlockModes(android.security.keystore
                            .KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(
                            android.security.keystore.KeyProperties
                                    .ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .setRandomizedEncryptionRequired(true)
                    .build());
            return gen.generateKey();
        }

        @Override public SecretKey decryptKey() throws Exception {
            KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);
            KeyStore.Entry entry = ks.getEntry(KEY_ALIAS, null);
            if (entry instanceof KeyStore.SecretKeyEntry) {
                return ((KeyStore.SecretKeyEntry) entry)
                        .getSecretKey();
            }
            return null;
        }
    }
}
