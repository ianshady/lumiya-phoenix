import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.res.CachePolicy;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import org.robolectric.RuntimeEnvironment;
import com.google.common.cache.Weigher;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/* BUILD 9.74 seams: transient body-exploding /
 * flicker-invisible episode on 9.73, gone after crash
 * restart (desk-a/desk-b: depth exonerated; disk poison
 * demoted by the transient evidence -- a poisoned file
 * would survive restart, and 9.73 changed no disk
 * format). Strong retention stays ON; proven in-memory
 * bugs gated individually: avatar recency touch, no
 * clearAll on foreground RUNNING_CRITICAL, previous-
 * store clear on surface recreation, heap-scaled prim
 * cap, disk self-heal on decode failure. Kill switch
 * completed (avatar/stub + trim) so off = true 9.71
 * weak revert. Planes depth + privacy alert kept. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build974SeamsTest {

    private SharedPreferences prefs;

    private static void setAppPrefs(SharedPreferences p) throws Exception {
        Field f = LumiyaApp.class.getDeclaredField("prefs");
        f.setAccessible(true);
        f.set(null, p);
    }

    @Before
    public void setUp() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        prefs = PreferenceManager.getDefaultSharedPreferences(ctx);
        prefs.edit().remove("strong_cache_enabled").commit();
        setAppPrefs(prefs);
    }

    @After
    public void tearDown() throws Exception {
        prefs.edit().remove("strong_cache_enabled").commit();
        setAppPrefs(null);
    }

    private static String read(String rel) throws Exception {
        File f = new File("../" + rel);
        return new String(Files.readAllBytes(f.toPath()),
                StandardCharsets.UTF_8);
    }

    static final class TestCache extends ResourceMemoryCache<String, Object> {
        final List<String> created = Collections.synchronizedList(
                new ArrayList<String>());
        TestCache() {
            super(CachePolicy.<String, Object>bytes("test974", 1000, 2,
                    new Weigher<String, Object>() {
                        public int weigh(String k, Object v) { return 1; }
                    }));
        }
        @Override protected ResourceRequest<String, Object> CreateNewRequest(
                String params, ResourceManager<String, Object> manager) {
            return new ResourceRequest<String, Object>(params, manager) {
                @Override public void execute() {
                    created.add(params);
                    completeRequest(new Object());
                }
                @Override public void cancelRequest() { super.cancelRequest(); }
            };
        }
    }

    private static Object request(TestCache c, String key) throws Exception {
        final Object[] out = new Object[1];
        final CountDownLatch latch = new CountDownLatch(1);
        c.RequestResource(key, new ResourceConsumer() {
            public void OnResourceReady(Object r, boolean intermediate) {
                if (!intermediate) { out[0] = r; latch.countDown(); }
            }
        });
        assertTrue(latch.await(5, TimeUnit.SECONDS));
        return out[0];
    }

    @Test
    public void strongCacheDefaultsOnKillSwitchOff() {
        // No pref set (the shipped state: no UI writes it):
        // strong retention stays on in 9.74.
        assertTrue("9.74 keeps strong cache by default",
                ResourceMemoryCache.strongCacheEnabled());
        prefs.edit().putBoolean("strong_cache_enabled", false).commit();
        assertFalse("kill switch off available",
                ResourceMemoryCache.strongCacheEnabled());
        prefs.edit().putBoolean("strong_cache_enabled", true).commit();
        assertTrue(ResourceMemoryCache.strongCacheEnabled());
    }

    @Test
    public void weakModeHasNoEntryCapAndTrimIsNoOp() throws Exception {
        prefs.edit().putBoolean("strong_cache_enabled", false).commit();
        // Kill switch off: entry cap 2 in the policy must NOT evict
        // holder-referenced values (9.71 weak behaviour), and
        // trim must not clear mid-session (desk-b rank 3).
        TestCache c = new TestCache();
        List<Object> held = new ArrayList<Object>();
        for (int i = 0; i < 5; i++) held.add(request(c, "k" + i));
        c.cleanUpCaches();
        assertEquals("weak cache retains all holder-held entries",
                5, c.cachedFinalCount());
        int before = c.created.size();
        request(c, "k0");
        assertEquals("weak hit, no reload", before, c.created.size());
        c.trim(15); // RUNNING_CRITICAL foreground
        c.trim(80); // COMPLETE
        c.trim(20); // UI_HIDDEN
        assertEquals("trim is a no-op with strong cache off",
                5, c.cachedFinalCount());
        assertEquals(5, held.size());
    }

    @Test
    public void strongModeTrimCriticalKeepsFinalsCompleteClears()
            throws Exception {
        prefs.edit().putBoolean("strong_cache_enabled", true).commit();
        TestCache c = new TestCache();
        request(c, "aa");
        c.trim(15); // RUNNING_CRITICAL: foreground, no clearAll
        assertEquals("RUNNING_CRITICAL must not clearAll finals",
                1, c.cachedFinalCount());
        c.trim(80); // COMPLETE (background): clearAll remains
        assertEquals(0, c.cachedFinalCount());
    }

    @Test
    public void killSwitchCoversAvatarStubAndTrimSourcePins()
            throws Exception {
        String store = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/DrawableStore.java");
        assertTrue("avatar/stub weak restore present",
                store.contains("weakKeys().weakValues()"));
        assertTrue("avatar/stub gated on kill switch",
                store.contains("strongCacheEnabled()"));
        assertTrue("strong caps kept for opt-in",
                // BUILD 9.96: cache cap min(limit+4, 68).
                store.contains("Math.min(avatarCountLimit + 16L, 80L)")
                && store.contains("maximumSize(32L)"));
        String rmc = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "res/ResourceMemoryCache.java");
        assertTrue("default on kept",
                rmc.contains(
                "getBoolean(\"strong_cache_enabled\", true)"));
        assertTrue("trim gated on kill switch",
                rmc.contains("if (!strongCacheEnabled())"));
    }

    @Test
    public void avatarRecencyTouchSourcePin() throws Exception {
        // Desk-b rank 1: drawn avatar/stub must touch cache
        // recency on weak-ref hit, else LRU evicts the live
        // (own) avatar under the strong cap.
        String entry = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/spatial/DrawListAvatarEntry.java");
        // 9.108: same recency touches, wrapped lines.
        assertTrue(entry.contains("drawableAvatarCache")
                && entry.contains(
                ".getIfPresent(this.objectAvatarInfo)"));
        assertTrue(entry.contains("drawableAvatarStubCache"));
    }

    @Test
    public void surfaceRecreatedClearsPreviousStoreSourcePin()
            throws Exception {
        // Desk-b rank 4: previous store cleared on surface
        // recreation (missed-shutdown path), before the new
        // RenderContext replaces it. No Flush of the old
        // manager in the new context (GLCleanup could delete
        // recycled handles).
        String r = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/WorldViewRenderer.java");
        int created = r.indexOf("public final void onSurfaceCreated"
                + "(GL10 gl10, EGLConfig eglConfig, boolean");
        assertTrue(created >= 0);
        int clear = r.indexOf("clearAllCaches()", created);
        int newRc = r.indexOf("new RenderContext(", created);
        assertTrue("previous-store clear before new context",
                clear > created && newRc > clear);
    }

    @Test
    public void primCapHeapScaled() throws Exception {
        // 768 x S: low-heap devices no longer pin 1536
        // prims' geometry+textures past the leaf budgets.
        assertEquals(384, CachePolicy.scaledEntryCount(
                768, 256L << 20));
        assertEquals(768, CachePolicy.scaledEntryCount(
                768, 512L << 20));
        assertEquals(1152, CachePolicy.scaledEntryCount(
                768, 2L << 30));
        String prim = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "res/geometry/PrimCache.java");
        assertTrue(prim.contains("scaledEntries(\"PrimCache\", 768)"));
        assertFalse(prim.contains("entries(\"PrimCache\", 1536)"));
    }

    @Test
    public void diskSelfHealOnDecodeFailure() throws Exception {
        // Corrupt mesh file: decode fails, file deleted so
        // next request re-downloads (no permanent poison).
        java.io.File f = java.io.File.createTempFile(
                "poison974", ".mesh",
                new java.io.File(System.getProperty("java.io.tmpdir")));
        java.nio.file.Files.write(f.toPath(),
                "not a mesh".getBytes(StandardCharsets.UTF_8));
        com.lumiyaviewer.lumiya.res.mesh.MeshCache cache =
                new com.lumiyaviewer.lumiya.res.mesh.MeshCache();
        Object result = cache.createResourceFromFile(
                new com.lumiyaviewer.lumiya.res.mesh.MeshCache.Key(
                        UUID.randomUUID(), 0), f);
        assertNull(result);
        assertFalse("poisoned mesh file deleted", f.exists());
        // Raw texture self-heal wired in TextureLoadRequest.
        String tex = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "res/textures/TextureCache.java");
        assertTrue(tex.contains("deleteQuietly(this.rawFile"));
        // JP2 poison gate: implausible header = deletable
        // poison; plausible J2C/JP2 = keep (transient OOM).
        java.io.File dir = new java.io.File(
                System.getProperty("java.io.tmpdir"));
        java.io.File bad = java.io.File.createTempFile(
                "bad974", ".jp2", dir);
        java.nio.file.Files.write(bad.toPath(),
                "<html>error</html>".getBytes(StandardCharsets.UTF_8));
        assertFalse(com.lumiyaviewer.lumiya.res.textures.TextureCache
                .isPlausibleJpeg2000(bad));
        java.io.File j2c = java.io.File.createTempFile(
                "j2c974", ".jp2", dir);
        java.nio.file.Files.write(j2c.toPath(),
                new byte[]{(byte) 0xff, 0x4f, (byte) 0xff, 0x51, 0, 0});
        assertTrue(com.lumiyaviewer.lumiya.res.textures.TextureCache
                .isPlausibleJpeg2000(j2c));
        java.io.File jp2 = java.io.File.createTempFile(
                "jp2974", ".jp2", dir);
        java.nio.file.Files.write(jp2.toPath(), new byte[]{
                0, 0, 0, 0x0c, 'j', 'P', ' ', ' ',
                0x0d, 0x0a, (byte) 0x87, 0x0a, 0, 0});
        assertTrue(com.lumiyaviewer.lumiya.res.textures.TextureCache
                .isPlausibleJpeg2000(jp2));
        bad.delete(); j2c.delete(); jp2.delete();
        // Mesh download closes before rename (no truncated
        // canonical .mesh from a crash in the window).
        String mesh = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "res/mesh/MeshCache.java");
        int close = mesh.indexOf("bufferedOutputStream.close();");
        int rename = mesh.indexOf("partFile.renameTo(this.outputFile)");
        assertTrue(close >= 0 && rename > close);
        // No whole-cache purge: disk formats are immutable
        // raw assets (mesh/jp2 by UUID) and versioned ETC2
        // sidecars (etc2v2 since 9.79's alpha gate, refresh
        // deletes etc2v1+etc2v2); transient evidence demotes.
        assertTrue(tex.contains("etc2v2/"));
    }

    @Test
    public void planesDepthAndPrivacyKept() throws Exception {
        // Depth fix kept (exonerated): non-rigged pass 2 no
        // depth-write, rigged keeps it (LaraX fence).
        assertFalse(AlphaMaskPolicy.alphaPoolDepthWrite(2, false));
        assertTrue(AlphaMaskPolicy.alphaPoolDepthWrite(2, true));
        assertTrue(AlphaMaskPolicy.alphaPoolDepthWrite(1, false));
        assertTrue(AlphaMaskPolicy.alphaPoolDepthWrite(3, false));
        String dp = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/drawable/DrawablePrim.java");
        assertTrue(dp.contains("alphaPoolDepthWrite(i, this.isRiggedMesh)"));
        // Privacy higher alert kept.
        String alarm = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "ui/settings/PrivacyAlarm.java");
        assertTrue(alarm.contains("privacy_higher"));
    }
}
