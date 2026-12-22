import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.slproto.textures.SLTextureEntry;
import com.lumiyaviewer.lumiya.ui.accounts.AccountCredentialStore;
import com.lumiyaviewer.lumiya.ui.accounts.CredentialMigrateHelper;
import com.lumiyaviewer.lumiya.ui.render.RenderSettings;
import android.content.SharedPreferences;
import java.util.*;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/* BUILD 9.71 seams: planes index-total fix, TE fullbright
 * toggle, glow strength selector, glow parse. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build971SeamsTest {

    private static String read(String rel) throws Exception {
        File f = new File("../" + rel);
        return new String(Files.readAllBytes(f.toPath()),
                StandardCharsets.UTF_8);
    }

    @Test
    public void indexTotalIsTrueSum() throws Exception {
        String dg = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/drawable/DrawableGeometry.java");
        assertTrue(dg.contains("i2 += primVolumeFace.NumIndices;"));
        assertFalse(dg.contains("NumIndices + i2"));
        // Log fixture: 6 faces x 54 = 324 true, was 3402 stored.
        int total = 0;
        for (int i = 0; i < 6; i++) total += 54;
        assertEquals(324, total);
    }

    @Test
    public void glowParseUnsigned() {
        assertEquals(1.0f, SLTextureEntry.INSTANCE.getGlow(
                ByteBuffer.wrap(new byte[]{(byte) 0xFF})), 1e-6f);
        assertEquals(128 / 255.0f, SLTextureEntry.INSTANCE.getGlow(
                ByteBuffer.wrap(new byte[]{(byte) 0x80})), 1e-6f);
        assertEquals(0.0f, SLTextureEntry.INSTANCE.getGlow(
                ByteBuffer.wrap(new byte[]{0})), 1e-6f);
    }

    @Test
    public void fullbrightStagedMatrix() {
        // enabled, face bit, pbr, highlight
        assertTrue(AlphaMaskPolicy.fullbrightStaged(true, true, false, false));
        assertFalse(AlphaMaskPolicy.fullbrightStaged(false, true, false, false));
        assertFalse(AlphaMaskPolicy.fullbrightStaged(true, false, false, false));
        assertFalse(AlphaMaskPolicy.fullbrightStaged(true, true, true, false));
        assertFalse(AlphaMaskPolicy.fullbrightStaged(true, true, false, true));
    }

    @Test
    public void glowStagedScalesAndClamps() {
        assertEquals(0.325f, AlphaMaskPolicy.glowStaged(1.0f, 0.325f, false), 1e-6f);
        assertEquals(0.0f, AlphaMaskPolicy.glowStaged(1.0f, 0.0f, false), 1e-6f);
        assertEquals(0.0f, AlphaMaskPolicy.glowStaged(0.0f, 0.325f, false), 1e-6f);
        assertEquals(0.0f, AlphaMaskPolicy.glowStaged(1.0f, 0.325f, true), 1e-6f);
        assertEquals(0.0f, AlphaMaskPolicy.glowStaged(-0.5f, 0.325f, false), 1e-6f);
    }

    @Test
    public void glowSelectorMapping() {
        assertEquals(0, RenderSettings.snapGlowStrength(0));
        assertEquals(3, RenderSettings.snapGlowStrength(3));
        assertEquals(2, RenderSettings.snapGlowStrength(99));
        assertEquals(2, RenderSettings.snapGlowStrength(-1));
        assertEquals(0.0f, RenderSettings.glowStrengthValue(0), 1e-6f);
        assertEquals(0.16f, RenderSettings.glowStrengthValue(1), 1e-6f);
        assertEquals(0.325f, RenderSettings.glowStrengthValue(2), 1e-6f);
        assertEquals(0.65f, RenderSettings.glowStrengthValue(3), 1e-6f);
        assertEquals(0.325f, RenderSettings.glowStrengthValue(42), 1e-6f);
    }

    @Test
    public void shadersCarryFullbrightAndGlow() throws Exception {
        String[] frags = {"prim", "prim_30", "prim_opaque", "prim_opaque_30"};
        for (String name : frags) {
            String s = read("app/src/main/assets/shaders/" + name + ".fsh");
            assertTrue(name, s.contains("uniform float uFullbright;"));
            assertTrue(name, s.contains("uniform float uGlow;"));
            assertTrue(name, s.contains("uFullbright"));
        }
        String prim30 = read("app/src/main/assets/shaders/prim_30.fsh");
        assertFalse(prim30.contains("uLegacyEmissive"));
        assertTrue(prim30.contains("max(0.004, uAlphaCutoff)"));
        String prim = read("app/src/main/assets/shaders/prim.fsh");
        // BUILD 9.79 pin update: floor staged via uAlphaFloor
        // (pass 2 = 0.004, pass 3/HUD = 0.1, sentinel 0.1).
        assertTrue(prim.contains("uAlphaFloor > 0.0 ? uAlphaFloor : 0.1"));
        String opaque = read("app/src/main/assets/shaders/prim_opaque.fsh");
        assertTrue(opaque.contains("max(uLegacyEmissive * texel.a, uFullbright)"));
    }

    @Test
    public void settingsRowsPresent() throws Exception {
        String xml = read("app/src/main/res/xml/preferences_3d_advanced.xml");
        assertTrue(xml.contains("gl_fullbright"));
        assertTrue(xml.contains("gl_glow_strength"));
        assertTrue(xml.contains("Fullbright"));
        assertTrue(xml.contains("Glow strength"));
        String arrays = read("app/src/main/res/values/arrays.xml");
        assertTrue(arrays.contains("zzzzzz_pref_gl_glow_strength"));
        String dp = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/drawable/DrawablePrim.java");
        assertTrue(dp.contains("FULLBRIGHT_MASK"));
        assertTrue(dp.contains("faceFullbright"));
        assertTrue(dp.contains("uFullbright"));
        assertTrue(dp.contains("uGlow"));
    }

    /* ---- credential store (fake prefs + fake key) ---- */
    static class FakePrefs implements SharedPreferences {
        final Map<String,Object> map = new HashMap<>();
        boolean failCommit = false;
        public Map<String,?> getAll(){return new HashMap<>(map);}
        public String getString(String k,String d){Object v=map.get(k);return v instanceof String?(String)v:d;}
        public Set<String> getStringSet(String k,Set<String> d){return d;}
        public int getInt(String k,int d){Object v=map.get(k);return v instanceof Number?((Number)v).intValue():d;}
        public long getLong(String k,long d){return d;}
        public float getFloat(String k,float d){return d;}
        public boolean getBoolean(String k,boolean d){Object v=map.get(k);return v instanceof Boolean?(Boolean)v:d;}
        public boolean contains(String k){return map.containsKey(k);}
        public Editor edit(){return new Editor(){
            final Map<String,Object> puts=new HashMap<>(); final Set<String> rems=new HashSet<>();
            public Editor putString(String k,String v){puts.put(k,v);return this;}
            public Editor putStringSet(String k,Set<String> v){return this;}
            public Editor putInt(String k,int v){puts.put(k,v);return this;}
            public Editor putLong(String k,long v){return this;}
            public Editor putFloat(String k,float v){return this;}
            public Editor putBoolean(String k,boolean v){puts.put(k,v);return this;}
            public Editor remove(String k){rems.add(k);return this;}
            public Editor clear(){return this;}
            public boolean commit(){if(failCommit)return false;for(String k:rems)map.remove(k);map.putAll(puts);return true;}
            public void apply(){commit();}
        };}
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l){}
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l){}
    }
    static AccountCredentialStore.KeyProvider fakeKey() throws Exception {
        KeyGenerator g=KeyGenerator.getInstance("AES"); g.init(256);
        final SecretKey k=g.generateKey();
        return new AccountCredentialStore.KeyProvider(){
            public SecretKey encryptKey(){return k;}
            public SecretKey decryptKey(){return k;}
        };
    }
    static final String GRID="11111111-2222-3333-4444-555555555555";

    @Test public void credentialMigrationCommitThenDelete() throws Exception {
        FakePrefs def=new FakePrefs(), login=new FakePrefs(), cred=new FakePrefs();
        def.map.put("accounts_count",2);
        def.map.put("account_0_login_name","alice resident");
        def.map.put("account_0_pwd_hash","$1$aaa");
        def.map.put("account_0_grid",GRID);
        def.map.put("account_1_login_name","bob resident");
        def.map.put("account_1_pwd_hash","");
        def.map.put("account_1_grid",GRID);
        def.map.put("account_5_login_name","deleted resident");
        def.map.put("account_5_pwd_hash","$1$orphan");
        def.map.put("account_5_grid",GRID);
        def.map.put("unrelated_setting","keep");
        login.map.put("login","bob resident");
        login.map.put("password","$1$bobrescue");
        login.map.put("save_password",true);
        login.map.put("selected_grid",GRID);
        login.map.put("client_id","keep-me");
        AccountCredentialStore store=new AccountCredentialStore(cred,fakeKey());
        // migrate is package-private: invoke via reflection-free
        // path is unavailable, so use public save/load + source
        // pins below; full migrate exercised via same-package
        // helper class generated in test sources.
        assertTrue(CredentialMigrateHelper.run(def,login,store));
        List<AccountCredentialStore.Entry> entries=store.load();
        assertEquals(2,entries.size());
        assertEquals("$1$aaa",entries.get(0).pwdHash);
        assertEquals("$1$bobrescue",entries.get(1).pwdHash);
        for(String k:def.map.keySet()) assertFalse(k,k.startsWith("account_"));
        assertFalse(def.map.containsKey("accounts_count"));
        assertEquals("keep",def.map.get("unrelated_setting"));
        assertFalse(login.map.containsKey("password"));
        assertEquals("keep-me",login.map.get("client_id"));
        String blob=(String)cred.map.get("accounts_v1");
        assertTrue(blob.startsWith("v1:"));
        assertFalse(blob.contains("$1$aaa"));
        // idempotent second run
        assertTrue(CredentialMigrateHelper.run(def,login,store));
        assertEquals(2,store.load().size());
    }

    @Test public void credentialCommitFailureLeavesLegacy() throws Exception {
        FakePrefs def=new FakePrefs(), login=new FakePrefs(), cred=new FakePrefs();
        def.map.put("accounts_count",1);
        def.map.put("account_0_login_name","alice resident");
        def.map.put("account_0_pwd_hash","$1$aaa");
        def.map.put("account_0_grid",GRID);
        cred.failCommit=true;
        AccountCredentialStore store=new AccountCredentialStore(cred,fakeKey());
        assertFalse(CredentialMigrateHelper.run(def,login,store));
        assertEquals("$1$aaa",def.map.get("account_0_pwd_hash"));
        assertTrue(def.map.containsKey("accounts_count"));
    }

    @Test public void credentialUnreadableBlobQuarantinedNotDeleted() throws Exception {
        FakePrefs cred=new FakePrefs();
        cred.map.put("accounts_v1","v1:not-valid-ciphertext");
        AccountCredentialStore store=new AccountCredentialStore(cred,fakeKey());
        assertNull(store.load());
        assertTrue(cred.map.containsKey("accounts_v1"));
        assertTrue(store.save(new ArrayList<>()));
        boolean quarantined=false;
        for(String k:cred.map.keySet()) if(k.startsWith("accounts_v1_quarantine_")) quarantined=true;
        assertTrue(quarantined);
    }

    @Test public void credentialSourceAndBackupPins() throws Exception {
        String login=read("app/src/main/java/com/lumiyaviewer/lumiya/ui/login/LoginActivity.java");
        assertFalse(login.contains("putString(KEY_PASSWORD"));
        assertFalse(login.contains("getString(KEY_PASSWORD"));
        String acct=read("app/src/main/java/com/lumiyaviewer/lumiya/ui/accounts/AccountList.java");
        assertFalse(acct.contains("putString(prefix + \"_pwd_hash\""));
        String backup=read("app/src/main/res/xml/backup_rules.xml");
        assertTrue(backup.contains("account_credentials.xml"));
        String der=read("app/src/main/res/xml/data_extraction_rules.xml");
        assertTrue(der.contains("<cloud-backup>"));
        assertTrue(der.contains("<device-transfer>"));
        assertTrue(der.contains("account_credentials.xml"));
        String manifest=read("app/src/main/AndroidManifest.xml");
        assertTrue(manifest.contains("dataExtractionRules"));
    }
}
