import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.res.CachePolicy;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.ui.settings.PrivacyAlarm;
import android.content.Context;
import android.preference.PreferenceManager;
import org.robolectric.RuntimeEnvironment;
import com.google.common.cache.Weigher;
import java.io.File;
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

/* BUILD 9.73 seams: prim pass-2 alpha-shell depth-write
 * (Firestorm alpha pool) + bounded strong cache T1-T7. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class Build973SeamsTest {

    /* BUILD 9.74: these 9.73
     * strong-cache seams opt in explicitly per test and
     * restore the default afterwards. */
    @Before
    public void enableStrongCache() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        PreferenceManager.getDefaultSharedPreferences(ctx).edit()
                .putBoolean("strong_cache_enabled", true).commit();
        java.lang.reflect.Field f =
                com.lumiyaviewer.lumiya.LumiyaApp.class
                        .getDeclaredField("prefs");
        f.setAccessible(true);
        f.set(null, PreferenceManager.getDefaultSharedPreferences(ctx));
    }

    @After
    public void restoreCacheDefault() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        PreferenceManager.getDefaultSharedPreferences(ctx).edit()
                .remove("strong_cache_enabled").commit();
        java.lang.reflect.Field f =
                com.lumiyaviewer.lumiya.LumiyaApp.class
                        .getDeclaredField("prefs");
        f.setAccessible(true);
        f.set(null, null);
    }

    private static String read(String rel) throws Exception {
        File f = new File("../" + rel);
        return new String(Files.readAllBytes(f.toPath()),
                StandardCharsets.UTF_8);
    }

    /* ---- planes: pass-2 alpha shell fixture ----
     * Authored shell triangle (black RGB, mip-washed alpha
     * 0.20) in front of the fixture's own alpha surface
     * (white, alpha 0.9), shell submitted first (reverse
     * spatial order, no distance sort). With depth-write
     * ON (pre-9.73 Phoenix pass 2) the surface behind
     * fails LESS and the pixel is 20% black over the
     * opaque background -- a solid-looking black plane
     * where the fixture surface should read through.
     * Firestorm LLDrawPoolAlpha::forwardRender: non-rigged
     * alpha pool writes NO depth (rigged pass does), so
     * both blend and the surface survives. */
    private static double shellPixel(boolean depthWrite) {
        double bg = 0.8;                 // opaque pass-1 bg
        double px = 0.0 * 0.20 + bg * 0.80;   // shell blends
        if (!depthWrite) {
            px = 1.0 * 0.9 + px * 0.1;   // surface behind blends too
        }
        return px;
    }

    @Test
    public void pass2ShellDepthWriteFixture() {
        assertTrue("depth-write shell occludes surface",
                shellPixel(true) < 0.7);
        assertTrue("no-depth-write shell lets surface through",
                shellPixel(false) > 0.95);
        // Policy: pass 2 non-rigged = no depth write;
        // rigged (LaraX sheer fence) keeps it; pass 1/3 keep it.
        assertFalse(AlphaMaskPolicy.alphaPoolDepthWrite(2, false));
        assertTrue(AlphaMaskPolicy.alphaPoolDepthWrite(2, true));
        assertTrue(AlphaMaskPolicy.alphaPoolDepthWrite(1, false));
        assertTrue(AlphaMaskPolicy.alphaPoolDepthWrite(3, false));
        assertTrue(AlphaMaskPolicy.alphaPoolDepthWrite(3, true));
    }

    @Test
    public void pass2DepthMaskWiredInDrawFast20Only() throws Exception {
        String dp = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/drawable/DrawablePrim.java");
        assertTrue(dp.contains("alphaPoolDepthWrite(i, this.isRiggedMesh)"));
        assertTrue(dp.contains("GLES20.glDepthMask(false)"));
        assertTrue(dp.contains("GLES20.glDepthMask(true)"));
    }

    /* ---- cache T1-T7 ---- */

    static final class TestCache extends ResourceMemoryCache<String, Integer> {
        final List<String> created = Collections.synchronizedList(
                new ArrayList<String>());
        TestCache(CachePolicy<String, Integer> p) { super(p); }
        @Override protected ResourceRequest<String, Integer> CreateNewRequest(
                String params, ResourceManager<String, Integer> manager) {
            return new ResourceRequest<String, Integer>(params, manager) {
                @Override public void execute() {
                    created.add(params);
                    completeRequest(Integer.valueOf(params.length()));
                }
                @Override public void cancelRequest() { super.cancelRequest(); }
            };
        }
    }

    private static CachePolicy<String, Integer> policy(
            long bytes, int entries, final int weightEach) {
        return CachePolicy.bytes("test", bytes, entries,
                new Weigher<String, Integer>() {
                    public int weigh(String k, Integer v) { return weightEach; }
                });
    }

    private static Integer request(TestCache c, String key) throws Exception {
        final Object[] out = new Object[1];
        final CountDownLatch latch = new CountDownLatch(1);
        c.RequestResource(key, new ResourceConsumer() {
            public void OnResourceReady(Object r, boolean intermediate) {
                if (!intermediate) { out[0] = r; latch.countDown(); }
            }
        });
        assertTrue(latch.await(5, TimeUnit.SECONDS));
        return (Integer) out[0];
    }

    @Test
    public void t1FlooredWeigherBoundsEntriesAndBytes() throws Exception {
        // Entry cap binds via floor: budget 1000, entries 4,
        // real weight 1 each -> floor 250, 5th evicts LRU.
        TestCache c = new TestCache(policy(1000, 4, 1));
        for (int i = 0; i < 4; i++) request(c, "k" + i);
        assertEquals(4, c.cachedFinalCount());
        request(c, "k0"); // touch -> MRU
        request(c, "k4");
        c.cleanUpCaches();
        assertTrue(c.cachedFinalCount() <= 4);
        int before = c.created.size();
        request(c, "k0");
        assertEquals("touched entry retained (hit)", before, c.created.size());
        // Byte budget binds: weight 600, budget 1000 -> 1 retained.
        TestCache c2 = new TestCache(policy(1000, 100, 600));
        request(c2, "aa"); request(c2, "bb"); c2.cleanUpCaches();
        assertEquals(1, c2.cachedFinalCount());
    }

    @Test
    public void t2OversizeDeliveredNotRetained() throws Exception {
        TestCache c = new TestCache(policy(100, 10, 500));
        assertEquals(Integer.valueOf(2), request(c, "zz"));
        c.cleanUpCaches();
        int before = c.created.size();
        request(c, "zz");
        assertTrue("oversize re-created, no wedge",
                c.created.size() > before);
    }

    @Test
    public void t3EvictionDoesNotDisposeHolderValue() throws Exception {
        // Eviction drops only the cache reference: a value a
        // holder still references stays fully usable, and
        // re-request after eviction creates a fresh one.
        TestCache c = new TestCache(policy(1000, 2, 1));
        Integer held = request(c, "held");
        request(c, "x1"); request(c, "x2"); c.cleanUpCaches();
        assertEquals(Integer.valueOf(4), held);
        int before = c.created.size();
        request(c, "held");
        assertTrue(c.created.size() > before);
    }

    @Test
    public void t4ClearAllEmptiesAndReloads() throws Exception {
        TestCache c = new TestCache(policy(10000, 100, 1));
        request(c, "aa"); request(c, "bb");
        assertEquals(2, c.cachedFinalCount());
        c.clearAll();
        assertEquals(0, c.cachedFinalCount());
        int before = c.created.size();
        request(c, "aa");
        assertTrue(c.created.size() > before);
    }

    @Test
    public void t5InvalidationDropsRetained() throws Exception {
        TestCache c = new TestCache(policy(10000, 100, 1));
        request(c, "mat");
        c.InvalidateCachedResult("mat");
        assertEquals(0, c.cachedFinalCount());
        int before = c.created.size();
        request(c, "mat");
        assertTrue(c.created.size() > before);
    }

    @Test
    public void t6TrimLevels() throws Exception {
        TestCache c = new TestCache(policy(10000, 100, 1));
        request(c, "aa");
        c.trim(5); // RUNNING_MODERATE: finals stay
        assertEquals(1, c.cachedFinalCount());
        c.trim(15); // RUNNING_CRITICAL foreground: finals
        // stay since 9.74 (no mid-session clearAll)
        assertEquals(1, c.cachedFinalCount());
        c.trim(80); // COMPLETE: all clear
        assertEquals(0, c.cachedFinalCount());
    }

    @Test
    public void t7ConcurrentStress() throws Exception {
        final TestCache c = new TestCache(policy(100000, 64, 10));
        ExecutorService ex = Executors.newFixedThreadPool(8);
        List<Future<?>> futs = new ArrayList<Future<?>>();
        for (int t = 0; t < 8; t++) {
            final int seed = t;
            futs.add(ex.submit(new Runnable() {
                public void run() {
                    try {
                        for (int i = 0; i < 200; i++) {
                            String k = "k" + ((seed * 31 + i) % 128);
                            request(c, k);
                            if (i % 50 == 0) c.touch(k);
                            if (i % 97 == 0) c.InvalidateCachedResult(k);
                        }
                    } catch (Exception e) { throw new RuntimeException(e); }
                }
            }));
        }
        for (Future<?> f : futs) f.get(30, TimeUnit.SECONDS);
        ex.shutdown();
        c.cleanUpCaches();
        assertTrue(c.cachedFinalCount() <= 64);
    }

    @Test
    public void cacheScaleAndBudgetPins() {
        assertEquals(0.5, CachePolicy.heapScale(256L << 20), 1e-9);
        assertEquals(1.0, CachePolicy.heapScale(512L << 20), 1e-9);
        assertEquals(1.5, CachePolicy.heapScale(2L << 30), 1e-9);
        assertEquals(0.5, CachePolicy.tierScale(256), 1e-9);
        assertEquals(1.0, CachePolicy.tierScale(512), 1e-9);
        assertEquals(1.5, CachePolicy.tierScale(1024), 1e-9);
    }

    @Test
    public void cacheWiringSourcePins() throws Exception {
        String rmc = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "res/ResourceMemoryCache.java");
        assertTrue(rmc.contains("maximumWeight"));
        assertTrue(rmc.contains("strong_cache_enabled"));
        String store = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/DrawableStore.java");
        assertTrue(store.contains("clearAllCaches"));
        assertTrue(store.contains("maximumSize"));
        String renderer = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/WorldViewRenderer.java");
        int clear = renderer.indexOf("clearAllCaches");
        int flush = renderer.indexOf("getGlResourceManager().Flush()");
        assertTrue(clear >= 0 && flush > clear);
        String app = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "LumiyaApp.java");
        assertTrue(app.contains("onTrimMemory"));
        // Fences: HUD/mipmap + shader untouched markers.
        String face = read("app/src/main/java/com/lumiyaviewer/lumiya/"
                + "render/drawable/DrawableFaceTexture.java");
        assertTrue(face.contains("touch("));
    }

    /* ---- Privacy higher alert ---- */

    @Test
    public void higherListSeparateAndFavoritePersist() {
        Context ctx = RuntimeEnvironment.getApplication();
        PreferenceManager.getDefaultSharedPreferences(ctx)
                .edit().clear().commit();
        UUID alice = UUID.randomUUID();
        UUID fav = UUID.randomUUID();
        /* BUILD 9.76: per-account storage. */
        UUID account = UUID.randomUUID();
        assertTrue(PrivacyAlarm.addToHigherList(ctx, account, alice, "Alice"));
        assertFalse(PrivacyAlarm.addToHigherList(ctx, account, alice, "Alice"));
        assertEquals(1, PrivacyAlarm.loadHigherList(ctx, account).size());
        assertEquals("alarm list untouched",
                0, PrivacyAlarm.loadList(ctx, account).size());
        assertTrue(PrivacyAlarm.isHigherListed(ctx, account, alice));
        assertNull(PrivacyAlarm.loadFavorite(ctx, account));
        PrivacyAlarm.saveFavorite(ctx, account, fav, "Safe Place");
        assertEquals(fav, PrivacyAlarm.loadFavorite(ctx, account).id);
        assertEquals("Safe Place",
                PrivacyAlarm.loadFavorite(ctx, account).name);
        PrivacyAlarm.clearFavorite(ctx, account);
        assertNull(PrivacyAlarm.loadFavorite(ctx, account));
        assertTrue(PrivacyAlarm.removeFromHigherList(ctx, account, alice));
        assertFalse(PrivacyAlarm.isHigherListed(ctx, account, alice));
    }

    @Test
    public void higherHideOnlineMaskCoupling() {
        // online=1, map=2, edit=4: revoking online also
        // revokes map, preserves edit + unknown bits.
        assertEquals(4, PrivacyAlarm.hideOnlineMask(7));
        assertEquals(0, PrivacyAlarm.hideOnlineMask(3));
        assertEquals(4, PrivacyAlarm.hideOnlineMask(5));
        assertEquals(0, PrivacyAlarm.hideOnlineMask(0));
        assertEquals(4 | 8, PrivacyAlarm.hideOnlineMask(7 | 8));
        assertTrue(PrivacyAlarm.needsHideOnline(1));
        assertTrue(PrivacyAlarm.needsHideOnline(2));
        assertFalse(PrivacyAlarm.needsHideOnline(4));
        assertFalse(PrivacyAlarm.needsHideOnline(0));
    }

    @Test
    public void higherOfflineReplyDecision() {
        long now = 100000L;
        assertTrue(PrivacyAlarm.shouldOfflineReply(
                true, true, 0, 0, 5, false, 0, now));
        // every IM once past the burst window
        assertTrue(PrivacyAlarm.shouldOfflineReply(
                true, true, 0, 0, 5, false, now - 1000, now));
        assertFalse("burst coalesced",
                PrivacyAlarm.shouldOfflineReply(
                        true, true, 0, 0, 5, false,
                        now - 100, now));
        assertFalse("autoresponse never re-triggers",
                PrivacyAlarm.shouldOfflineReply(
                        true, true, 20, 0, 5, false, 0, now));
        assertFalse("stored offline IM",
                PrivacyAlarm.shouldOfflineReply(
                        true, true, 0, 1, 5, false, 0, now));
        assertFalse("empty", PrivacyAlarm.shouldOfflineReply(
                true, true, 0, 0, 0, false, 0, now));
        assertFalse("self", PrivacyAlarm.shouldOfflineReply(
                true, true, 0, 0, 5, true, 0, now));
        assertFalse("unlisted",
                PrivacyAlarm.shouldOfflineReply(
                        true, false, 0, 0, 5, false, 0, now));
        assertFalse("disabled",
                PrivacyAlarm.shouldOfflineReply(
                        false, true, 0, 0, 5, false, 0, now));
        assertEquals("User not online - message will be "
                + "stored and delivered later.",
                PrivacyAlarm.OFFLINE_REPLY_TEXT);
    }

    @Test
    public void higherArrivalEpisodeIndependent() {
        UUID alice = UUID.randomUUID();
        List<PrivacyAlarm.Entry> entries = Arrays.asList(
                new PrivacyAlarm.Entry(alice, "Alice"));
        Set<UUID> here = new HashSet<UUID>(
                Arrays.asList(alice));
        Set<UUID> away = new HashSet<UUID>();
        long t0 = 1000000L;
        assertEquals(1, PrivacyAlarm.higherArrivals(
                entries, here, t0).size());
        assertEquals("once per episode", 0,
                PrivacyAlarm.higherArrivals(
                        entries, here, t0 + 5000).size());
        PrivacyAlarm.higherArrivals(entries, away, t0 + 6000);
        assertEquals("cooldown blocks flap", 0,
                PrivacyAlarm.higherArrivals(
                        entries, here, t0 + 7000).size());
        PrivacyAlarm.higherArrivals(entries, away, t0 + 8000);
        assertEquals("re-armed after cooldown", 1,
                PrivacyAlarm.higherArrivals(entries, here,
                        t0 + 61000).size());
        // landmark filter: invType 3 + real asset only
        assertTrue(PrivacyAlarm.isLandmarkEntry(
                3, UUID.randomUUID()));
        assertFalse(PrivacyAlarm.isLandmarkEntry(
                3, new UUID(0, 0)));
        assertFalse(PrivacyAlarm.isLandmarkEntry(
                7, UUID.randomUUID()));
    }

    @Test
    public void higherWiringSourcePins() throws Exception {
        String circuit = read("app/src/main/java/com/"
                + "lumiyaviewer/lumiya/slproto/"
                + "SLAgentCircuit.java");
        assertTrue(circuit.contains(
                "tryAcquireOfflineReply"));
        assertTrue(circuit.contains(
                "enforceHigherAlertRights(this,"));
        assertTrue(circuit.contains(
                "PrivacyAlarm.OFFLINE_REPLY_TEXT, 20"));
        String minimap = read("app/src/main/java/com/"
                + "lumiyaviewer/lumiya/slproto/modules/"
                + "SLMinimap.java");
        assertTrue(minimap.contains(
                "onRegionAgents(seenAgentUUIDs,"));
        String xml = read("app/src/main/res/xml/"
                + "preferences_privacy.xml");
        assertTrue(xml.contains("privacy_higher_enabled"));
        assertTrue(xml.contains("privacy_higher_add"));
        assertTrue(xml.contains(
                "privacy_higher_favorite_pref"));
        String settings = read("app/src/main/java/com/"
                + "lumiyaviewer/lumiya/ui/settings/"
                + "SettingsFragment.java");
        assertTrue(settings.contains(
                "showHigherFavoritePicker"));
        assertTrue(settings.contains("addToHigherList")
                || settings.contains("enforceHigherRights"));
        String alarm = read("app/src/main/java/com/"
                + "lumiyaviewer/lumiya/ui/settings/"
                + "PrivacyAlarm.java");
        assertTrue(alarm.contains("FT_FAVORITE"));
        assertTrue(alarm.contains(
                "TeleportToLandmarkAsset(favorite.id)"));
        assertTrue(alarm.contains("GrantFriendRights"));
    }
}
