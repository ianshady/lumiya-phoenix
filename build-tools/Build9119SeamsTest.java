import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.render.DrawableObject;
import com.lumiyaviewer.lumiya.render.spatial.DrawList;
import com.lumiyaviewer.lumiya.res.executors.HTTPFetchExecutor;
import com.lumiyaviewer.lumiya.res.textures.TextureCompressedCache;
import com.lumiyaviewer.lumiya.slproto.prims.SLMaterialStore;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* BUILD 9.119 seams (Firestorm comparison first):
 * fetch flood: HTTP semaphore high-water form
 * (Firestorm non-pipelined 40/20, mobile sync-OkHttp
 * 32), in-system bound 4x effective, medium/far/
 * unseen park in priority deferred queue, bypass/
 * close always admit, pool construct/resize clamped;
 * legacy materials: Firestorm GET queue async per
 * idle (1 s throttle is PUT-only) -> 4 threads,
 * 250 ms spacing, coalesce only below full batch;
 * crowd frame: alpha scratch reuse identical order.
 * Near-trim 20 m / thermal / cabinets untouched.
 * Rig only; no device claim. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9119SeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
    private static void pin(String p, String needle)
            throws Exception {
        assertTrue(p + " missing: " + needle,
                src(p).contains(needle));
    }

    @Test public void fetchConcurrencyCeiling() {
        assertEquals(32,
            TextureCompressedCache.MAX_HTTP_CONCURRENCY);
        // User 128 can no longer construct/run 128-wide.
        assertEquals(32, TextureCompressedCache
            .effectiveDownloadCap(128, 0, false));
        assertEquals(32, TextureCompressedCache
            .effectiveDownloadCap(128, 0, false, false, 0));
        // Lower user cap still wins; squeezes unchanged.
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(8, 0, false));
        assertEquals(16, TextureCompressedCache
            .effectiveDownloadCap(128, 0, false, true));
        assertEquals(8, TextureCompressedCache
            .effectiveDownloadCap(128, 200, false));
        assertEquals(16, TextureCompressedCache
            /* 9.120 intentional: latched squeeze 16 */
            .effectiveDownloadCap(128, 0, true));
        assertEquals(4, TextureCompressedCache
            .effectiveDownloadCap(128, 0, false, false, 4));
    }

    @Test public void fetchInSystemBound() {
        assertEquals(128, TextureCompressedCache
            .fetchInSystemBound(32));
        assertEquals(64, TextureCompressedCache
            .fetchInSystemBound(16));
        assertEquals(32, TextureCompressedCache
            .fetchInSystemBound(8));
        assertEquals(32, TextureCompressedCache
            .fetchInSystemBound(1));
        // Scan shape: 104 active + 1141 queued parks
        // medium/far/unseen; bypass/close never park.
        int bound = TextureCompressedCache
            .fetchInSystemBound(32);
        assertFalse(TextureCompressedCache
            .admitWithinBound(false, 1, 1245, bound));
        assertFalse(TextureCompressedCache
            .admitWithinBound(false, 2, bound, bound));
        assertFalse(TextureCompressedCache
            .admitWithinBound(false, -1, bound, bound));
        assertTrue(TextureCompressedCache
            .admitWithinBound(false, 2, bound - 1, bound));
        assertTrue(TextureCompressedCache
            .admitWithinBound(false, 0, 1245, bound));
        assertTrue(TextureCompressedCache
            .admitWithinBound(true, 2, 1245, bound));
        assertTrue(TextureCompressedCache
            .admitWithinBound(true, -1, 1245, bound));
    }

    @Test public void httpPoolClamp() {
        HTTPFetchExecutor pool =
            HTTPFetchExecutor.INSTANCE.getInstance();
        int orig = Math.max(pool.getCorePoolSize(),
            pool.getMaximumPoolSize());
        try {
            TextureCompressedCache.resizeHttpPool(128);
            assertEquals(32, pool.getCorePoolSize());
            assertEquals(32, pool.getMaximumPoolSize());
            TextureCompressedCache.resizeHttpPool(8);
            assertEquals(8, pool.getCorePoolSize());
            assertEquals(8, pool.getMaximumPoolSize());
        } finally {
            TextureCompressedCache.resizeHttpPool(orig);
        }
    }

    @Test public void fetchBoundWiring() throws Exception {
        pin("res/textures/TextureCompressedCache.java",
            "admitWithinBoundNow(this)");
        pin("res/textures/TextureCompressedCache.java",
            "boundParkedTotal");
        pin("res/textures/TextureCompressedCache.java",
            "httpInSystem=");
        pin("res/executors/HTTPFetchExecutor.java",
            "MAX_HTTP_CONCURRENCY");
        // Drain bound + stale discard both present.
        String tcc = src(
            "res/textures/TextureCompressedCache.java");
        assertTrue(tcc.contains("isStaleDemand()"));
        assertTrue(tcc.contains(
            "drain refills only to"));
    }

    @Test public void legacyDrainBound() throws Exception {
        assertEquals(4, SLMaterialStore.LEGACY_FETCH_THREADS);
        assertEquals(250L,
            SLMaterialStore.LEGACY_POST_SPACING_MS);
        // 699-ID burst: ceil(699/50)=14 batches at
        // <=4 POST/s spacing drains in ~3.5 s of
        // spacing (was >=14 s serial), bounded.
        assertTrue(SLMaterialStore.coalesceNeeded(0));
        assertTrue(SLMaterialStore.coalesceNeeded(49));
        assertFalse(SLMaterialStore.coalesceNeeded(50));
        assertFalse(SLMaterialStore.coalesceNeeded(699));
        pin("slproto/prims/SLMaterialStore.java",
            "newFixedThreadPool(");
        pin("slproto/prims/SLMaterialStore.java",
            "LEGACY_POST_SPACING_MS");
    }

    @Test public void alphaScratchEquivalence() {
        // Null-object list: distances 0, flagged subset,
        // equal-depth reverse list order both paths.
        List<DrawableObject> objs = new ArrayList<>();
        for (int i = 0; i < 8; i++) objs.add(null);
        int[] passes = {2, 0, 2, 2, 0, 2, 0, 2};
        int[] expected = DrawList.buildAlphaOrder(
            objs, passes, 0f, 0f, 0f);
        DrawList dl = new DrawList(null,
            new ArrayList<>(), new ArrayList<>(),
            new ArrayList<>(), new ArrayList<>(), 10, null);
        int n = dl.alphaOrderInto(objs, passes, 0f, 0f, 0f);
        assertEquals(expected.length, n);
        assertTrue(Arrays.equals(expected,
            Arrays.copyOf(dl.alphaScratchOrder(), n)));
        // Scratch reuse: second call same buffers.
        int[] buf = dl.alphaScratchOrder();
        int n2 = dl.alphaOrderInto(objs,
            new int[8], 5f, 5f, 5f);
        assertEquals(0, n2);
        assertSame(buf, dl.alphaScratchOrder());
        // Empty/null safe.
        assertEquals(0, dl.alphaOrderInto(
            null, null, 0f, 0f, 0f));
    }

    @Test public void crowdWiringAndFences()
            throws Exception {
        pin("render/WorldViewRenderer.java",
            "alphaOrderInto(arrayList");
        String r = src("render/WorldViewRenderer.java");
        assertFalse(r.contains(
            "DrawList.buildAlphaOrder(arrayList"));
        pin("slproto/https/SLHTTPSConnection.java",
            "new ConnectionPool(16,");
        // Fences: no thermal/Adaptive auto-enable in
        // touched fetch path.
        String tcc = src(
            "res/textures/TextureCompressedCache.java");
        assertFalse(tcc.contains("thermalFloorEnabled = true"));
        assertFalse(tcc.contains("adaptiveGraphicsEnabled = true"));
    }
}
