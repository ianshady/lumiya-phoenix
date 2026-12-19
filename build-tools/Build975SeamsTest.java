import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.dao.Chatter;
import com.lumiyaviewer.lumiya.render.glres.textures.AstcEncoder;
import com.lumiyaviewer.lumiya.render.glres.textures.Etc2AlphaEncoder;
import com.lumiyaviewer.lumiya.ui.settings.CacheClearer;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/* BUILD 9.75: ASTC/ETC2 selector, split cache,
 * chat/IM backup. HUD fence stays Build929. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build975SeamsTest {

    private static String read(String rel) throws Exception {
        return new String(Files.readAllBytes(
                new File("../" + rel).toPath()), StandardCharsets.UTF_8);
    }

    @Test public void selectorDefaultsEtc2AndParsesAstc()
            throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        SharedPreferences p =
                PreferenceManager.getDefaultSharedPreferences(ctx);
        GlobalOptions go = GlobalOptions.INSTANCE.getInstance();
        p.edit().remove("gl_texture_compression").commit();
        go.updateFromPreferences(ctx, p);
        assertFalse(go.textureCompressionAstc);
        p.edit().putString("gl_texture_compression", "astc").commit();
        go.updateFromPreferences(ctx, p);
        assertTrue(go.textureCompressionAstc);
        p.edit().putString("gl_texture_compression", "etc2").commit();
        go.updateFromPreferences(ctx, p);
        assertFalse(go.textureCompressionAstc);
        String perf = read("app/src/main/res/xml/preferences_3d_perf.xml");
        assertTrue(perf.contains("gl_texture_compression"));
        assertTrue(perf.contains("zzzzzzz_pref_gl_texture_compression"));
        String arrays = read("app/src/main/res/values/arrays.xml");
        assertTrue(arrays.contains("ASTC"));
        assertTrue(arrays.contains("<item>astc</item>"));
    }

    @Test public void astcGradientAcceptedNoiseRejected() {
        int w = 64, h = 64;
        byte[] rgba = new byte[w * h * 4];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int i = (y * w + x) * 4;
            rgba[i] = (byte) (x * 4);
            rgba[i + 1] = (byte) (y * 4);
            rgba[i + 2] = (byte) 128;
            rgba[i + 3] = (byte) (128 + x);
        }
        Etc2AlphaEncoder.Result r = AstcEncoder.encodeMipChain(rgba, w, h);
        assertTrue("mean=" + r.meanAbsError + " bad=" + r.badTexelFraction,
                r.accepted);
        assertEquals(AstcEncoder.encodedSize(w, h), r.levels[0].length);
        assertTrue(r.levels[0].length < w * h); // < ETC2 RGBA bytes
        byte[] sidecar = AstcEncoder.serialize(r, w, h);
        Etc2AlphaEncoder.Result back =
                AstcEncoder.deserialize(sidecar, w, h);
        assertNotNull(back);
        assertTrue(back.accepted);
        assertArrayEquals(r.levels[0], back.levels[0]);
        assertNull(AstcEncoder.deserialize(sidecar, 32, h));

        Random rnd = new Random(42);
        byte[] noise = new byte[w * h * 4];
        rnd.nextBytes(noise);
        Etc2AlphaEncoder.Result n =
                AstcEncoder.encodeMipChain(noise, w, h);
        assertFalse(n.accepted);
        Etc2AlphaEncoder.Result rej = AstcEncoder.deserialize(
                AstcEncoder.serialize(n, w, h), w, h);
        assertNotNull(rej);
        assertFalse(rej.accepted);
        assertEquals(37812, AstcEncoder.GL_COMPRESSED_RGBA_ASTC_6X6_KHR);
    }

    @Test public void astcFallbackAndCacheVersioningPinned()
            throws Exception {
        String gl = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/glres/textures/GLLoadedTexture.java");
        assertTrue(gl.contains("GL_KHR_texture_compression_astc_ldr"));
        assertTrue(gl.contains("astcSupported"));
        String cache = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "res/textures/TextureCache.java");
        assertTrue(cache.contains("astc6v1"));
        assertTrue(cache.contains("etc2v1") || cache.contains("Etc2"));
        String refresh = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "res/textures/TextureRefresher.java");
        assertTrue(refresh.contains("deleteAstcCacheFiles"));
        assertTrue(refresh.contains("deleteEtc2CacheFiles"));
    }

    @Test public void textureClearScopeSentinels() throws Exception {
        File base = Files.createTempDirectory(
                new File("rbtmp-192").toPath(), "cache975").toFile();
        String[] keep = {"mesh", "database", "world_sounds", "screenshots"};
        String[] clear = {"tex2", "textures", "bitmaps", "baker"};
        for (String d : keep) {
            File dir = new File(base, d); dir.mkdirs();
            Files.write(new File(dir, "keep.txt").toPath(),
                    "x".getBytes(StandardCharsets.UTF_8));
        }
        for (String d : clear) {
            File dir = new File(base, d); dir.mkdirs();
            Files.write(new File(dir, "gone.txt").toPath(),
                    "x".getBytes(StandardCharsets.UTF_8));
        }
        int n = CacheClearer.clearTextureDisk(
                Collections.singletonList(base), null);
        assertEquals(4, n);
        for (String d : keep) {
            assertTrue(d, new File(base, d + "/keep.txt").exists());
        }
        for (String d : clear) {
            assertFalse(d, new File(base, d + "/gone.txt").exists());
        }
        assertEquals(CacheClearer.Kind.TEXTURE,
                CacheClearer.kindForKey("clear_cache_texture"));
        assertEquals(CacheClearer.Kind.CHAT,
                CacheClearer.kindForKey("clear_cache_chat"));
        assertEquals(CacheClearer.Kind.INVENTORY,
                CacheClearer.kindForKey("clear_cache_inventory"));
        assertEquals(CacheClearer.Kind.BACKUP,
                CacheClearer.kindForKey("backup_chat"));
        String xml = read("app/src/main/res/xml/preferences_cache.xml");
        assertTrue(xml.contains("clear_cache_texture"));
        assertTrue(xml.contains("clear_cache_chat"));
        assertTrue(xml.contains("clear_cache_inventory"));
        assertTrue(xml.contains("backup_chat"));
        assertFalse(xml.contains("android:key=\"clear_cache\""));
    }

    @Test public void chatAndInventoryClearSeamsPinned()
            throws Exception {
        String acm = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "slproto/users/manager/ActiveChattersManager.java");
        assertTrue(acm.contains("clearAllChatHistory"));
        assertTrue(acm.contains("chatMessageDao.deleteAll()"));
        assertTrue(acm.contains("setLastMessageID(null)"));
        String inv = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "orm/InventoryDB.java");
        assertTrue(inv.contains("clearAllEntries"));
        assertTrue(inv.contains("delete(\"Entries\""));
        assertFalse(inv.contains("delete(\"DBVersion\""));
        String sf = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "ui/settings/SettingsFragment.java");
        assertTrue(sf.contains("Sign in first"));
        assertTrue(sf.contains("MediaStore.Downloads"));
        assertTrue(sf.contains("clearAllFetchState"));
    }

    @Test public void backupFormatGroupsAndEmpty() {
        UUID user = UUID.randomUUID();
        Chatter local = new Chatter(1L, 0, null, true, false, 0, null, null);
        Chatter im = new Chatter(2L, 1, user, true, true, 3, 9L, null);
        ChatMessage a = msg(1L, 1L, "Alice", "hello local", 1000L);
        ChatMessage b = msg(2L, 2L, "Bob", "hi in IM", 2000L);
        Map<UUID, String> names = new HashMap<UUID, String>();
        names.put(user, "Bob Resident");
        String text = CacheClearer.formatBackup(
                Arrays.asList(b, a), Arrays.asList(local, im), names,
                "Me Resident", new Date(3000L));
        assertTrue(text.contains("Local chat"));
        assertTrue(text.contains("IM - Bob Resident"));
        assertTrue(text.contains("Alice: hello local"));
        assertTrue(text.contains("Bob: hi in IM"));
        assertTrue(text.indexOf("hello local")
                < text.indexOf("hi in IM"));
        String empty = CacheClearer.formatBackup(
                Collections.<ChatMessage>emptyList(),
                Collections.<Chatter>emptyList(), names,
                "Me", new Date(0L));
        assertTrue(empty.contains("No chat or IM history"));
        assertEquals("a_b_c", CacheClearer.sanitizeFileName("a/b c"));
    }

    private static ChatMessage msg(long id, long chatter, String sender,
            String text, long when) {
        ChatMessage m = new ChatMessage();
        m.setId(id); m.setChatterID(chatter);
        m.setTimestamp(new Date(when));
        m.setOrigTimestamp(new Date(when));
        m.setOffline(Boolean.FALSE);
        m.setSenderName(sender); m.setMessageText(text);
        return m;
    }
}
