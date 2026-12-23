import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import com.google.common.cache.Weigher;
import com.lumiyaviewer.lumiya.render.RenderContext;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.render.glres.GLLoadQueue;
import com.lumiyaviewer.lumiya.render.glres.GLResourceCache;
import com.lumiyaviewer.lumiya.render.glres.GLSizedResource;
import com.lumiyaviewer.lumiya.render.glres.textures.AlphaMaskPolicy;
import com.lumiyaviewer.lumiya.render.tex.DrawableTextureParams;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.CachePolicy;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.res.ResourceManager;
import com.lumiyaviewer.lumiya.res.ResourceMemoryCache;
import com.lumiyaviewer.lumiya.res.ResourceRequest;
import com.lumiyaviewer.lumiya.res.executors.Startable;
import com.lumiyaviewer.lumiya.res.executors.StartingExecutor;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.res.textures.TextureDiskCacheEvictor;

/* BUILD 9.105 seams (red-first): seat faces are tint-alpha-0
 * authored-hidden (Firestorm parity, HUD fence) and must NOT
 * be fetched/drawn; the genuine defects are strand routes
 * (fetch/start/GL-queue completion, stuck holder), glow +
 * selection parity for alpha-0, and cache recency/eviction
 * triggering. Rig only; grey/flashing verdict is Nessa's. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9105SeamsTest {
    static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/" + p)),
            "UTF-8");
    }

    @Test public void alphaZeroMaskMatrix() {
        // glow 0: mask 0 everywhere (seat + HUD fence)
        for (int pass : new int[]{1, 2, 3}) {
            assertEquals(0, AlphaMaskPolicy.tintAlphaZeroMask(
                0f, pass, true, false, false, false));
            assertEquals(0, AlphaMaskPolicy.tintAlphaZeroMask(
                0f, pass, true, true, false, false));
        }
        // glow > 0, GL20 world: main blended (request, discard
        // by alpha), glow-source opaque pass 1, never shadow,
        // never HUD pass 3, never ES1
        assertEquals(2, AlphaMaskPolicy.tintAlphaZeroMask(
            0.5f, 1, true, false, false, false));
        assertEquals(2, AlphaMaskPolicy.tintAlphaZeroMask(
            0.5f, 2, true, false, false, false));
        assertEquals(1, AlphaMaskPolicy.tintAlphaZeroMask(
            0.5f, 1, true, true, false, false));
        assertEquals(0, AlphaMaskPolicy.tintAlphaZeroMask(
            0.5f, 1, true, false, false, true));
        assertEquals(0, AlphaMaskPolicy.tintAlphaZeroMask(
            0.5f, 3, true, false, false, false));
        assertEquals(0, AlphaMaskPolicy.tintAlphaZeroMask(
            0.5f, 1, false, false, false, false));
        // selected alpha-0: outline pass 3 (binds/requests)
        assertEquals(3, AlphaMaskPolicy.tintAlphaZeroMask(
            0f, 3, true, false, true, false));
        assertEquals(3, AlphaMaskPolicy.tintAlphaZeroMask(
            0f, 3, false, false, true, false));
    }

    @Test public void startingExecutorStartThrowCompletes()
            throws Exception {
        StartingExecutor ex = new StartingExecutor(1);
        final AtomicInteger failed = new AtomicInteger();
        final AtomicInteger started = new AtomicInteger();
        ex.queueRequest(new Startable() {
            public void start() { throw new RuntimeException("boom"); }
            public void onStartFailed(Throwable t) {
                failed.incrementAndGet();
            }
        });
        assertEquals("start throw must complete the request",
            1, failed.get());
        // slot freed: next request starts
        ex.queueRequest(new Startable() {
            public void start() { started.incrementAndGet(); }
        });
        assertEquals(1, started.get());
    }

    static final class FakeLoadable
            implements GLLoadQueue.GLLoadable {
        final AtomicInteger failed = new AtomicInteger();
        final AtomicInteger completed = new AtomicInteger();
        public void GLCompleteLoad() { completed.incrementAndGet(); }
        public void GLFailLoad() { failed.incrementAndGet(); }
        public int GLGetLoadSize() { return 0; }
        public int GLLoad(RenderContext rc,
                GLLoadQueue.GLLoadHandler h) { return 0; }
    }
    static final class FakeQueue extends GLLoadQueue {
        public void RunLoadQueue(RenderContext rc) {}
    }

    @Test public void stopLoadQueueDrainsWithFailure() {
        FakeQueue q = new FakeQueue();
        FakeLoadable a = new FakeLoadable();
        FakeLoadable b = new FakeLoadable();
        q.add(a); q.add(b);
        q.StopLoadQueue();
        assertEquals(1, a.failed.get());
        assertEquals(1, b.failed.get());
        // add after stop fails immediately, never queues dead
        FakeLoadable c = new FakeLoadable();
        q.add(c);
        assertEquals(1, c.failed.get());
    }

    static final class TestCache
            extends ResourceMemoryCache<String, Object> {
        final List<String> created = Collections.synchronizedList(
            new ArrayList<String>());
        TestCache() {
            super(CachePolicy.<String, Object>bytes("test9105",
                1000, 2, new Weigher<String, Object>() {
                    public int weigh(String k, Object v) {
                        return 1;
                    }
                }));
        }
        @Override protected ResourceRequest<String, Object>
                CreateNewRequest(String params,
                        ResourceManager<String, Object> manager) {
            return new ResourceRequest<String, Object>(
                    params, manager) {
                @Override public void execute() {
                    created.add(params);
                    completeRequest(new Object());
                }
            };
        }
    }
    static Object request(TestCache c, String key) throws Exception {
        final Object[] out = new Object[1];
        final CountDownLatch latch = new CountDownLatch(1);
        c.RequestResource(key, new ResourceConsumer() {
            public void OnResourceReady(Object r, boolean inter) {
                if (!inter) { out[0] = r; latch.countDown(); }
            }
        });
        assertTrue(latch.await(5, TimeUnit.SECONDS));
        return out[0];
    }

    @Test public void memoryTouchAndHitUpdateRecency()
            throws Exception {
        // touch: A loaded first, touched, then B, C evict B not A
        TestCache c = new TestCache();
        Object a = request(c, "A");
        request(c, "B");
        c.touch("A");
        request(c, "C");
        c.cleanUpCaches();
        int before = c.created.size();
        assertSame("touched A retained", a, request(c, "A"));
        assertEquals(before, c.created.size());
        request(c, "B");
        assertTrue("untouched B was evicted",
            c.created.size() > before);
        // hit delivery also refreshes recency
        TestCache c2 = new TestCache();
        Object a2 = request(c2, "A");
        request(c2, "B");
        assertSame(a2, request(c2, "A")); // hit
        request(c2, "C");
        c2.cleanUpCaches();
        int before2 = c2.created.size();
        assertSame("hit A retained", a2, request(c2, "A"));
        assertEquals(before2, c2.created.size());
    }

    @Test public void diskEvictorBothTreesFutureMtime()
            throws Exception {
        File base = Files.createTempDirectory("ev9105").toFile();
        File tex2 = new File(base, "tex2");
        File textures = new File(base, "textures");
        tex2.mkdirs(); textures.mkdirs();
        long now = System.currentTimeMillis();
        File old1 = write(tex2, "old1.raw", 600, now - 3600_000L);
        File old2 = write(textures, "old2.jp2", 600, now - 3500_000L);
        File future = write(tex2, "future.raw", 600,
            now + 86400_000L);
        // duplicate/overlapping roots must not double-count
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(tex2, textures, tex2),
                1000, now, 15 * 60_000L);
        assertTrue("cap enforced across both trees: after="
            + r.bytesAfter, r.bytesAfter <= 1000);
        assertFalse(old1.exists() && old2.exists());
        assertTrue("future mtime clamped, not exempt forever",
            future.lastModified() <= now + 5000);
    }
    static File write(File dir, String name, int bytes, long mtime)
            throws Exception {
        File f = new File(dir, name);
        Files.write(f.toPath(), new byte[bytes]);
        assertTrue(f.setLastModified(mtime));
        return f;
    }

    @Test public void touchCacheFileThrottleBelowGrace()
            throws Exception {
        File f = File.createTempFile("touch9105", ".raw");
        long now = System.currentTimeMillis();
        assertTrue(f.setLastModified(now - 20 * 60_000L));
        TextureCache.touchCacheFile(f);
        assertTrue("20-min-old hot file touched (grace 15m)",
            now - f.lastModified() < 60_000L);
        assertTrue(f.setLastModified(now + 86400_000L));
        TextureCache.touchCacheFile(f);
        assertTrue("future mtime clamped",
            f.lastModified() <= System.currentTimeMillis() + 5000);
        f.delete();
    }

    @Test public void holderStateAccessorsAndBackoff()
            throws Exception {
        DrawableFaceTexture h = new DrawableFaceTexture(
            DrawableTextureParams.INSTANCE.create(
                UUID.randomUUID(), TextureClass.Prim));
        assertFalse(h.isTextureRequested());
        assertEquals(0, h.requestAgeMs(System.currentTimeMillis()));
        assertEquals(0, h.retryBackoffRemainingMs(
            System.currentTimeMillis()));
        // non-null non-GL delivery must not strand
        h.OnResourceReady(new Object(), false);
        assertFalse(h.isTextureRequested());
        assertTrue("failure backoff armed",
            h.retryBackoffRemainingMs(
                System.currentTimeMillis()) > 0);
        assertTrue(h.failureStreak() >= 1);
    }

    @Test public void completionAndCacheSourcePins()
            throws Exception {
        String fetch = src("res/textures/TextureCompressedCache.java");
        assertTrue(fetch.contains("BUILD 9.105"));
        assertTrue(fetch.contains("catch (Throwable"));
        assertTrue(fetch.contains("onStartFailed"));
        String tex = src("res/textures/TextureCache.java");
        assertTrue(tex.contains("onStartFailed"));
        assertTrue(tex.contains("DISK_EVICT_PENDING"));
        assertTrue(tex.contains("maybeEvictDiskCache(false,"));
        assertTrue(tex.contains("touchDiskBundle"));
        String async = src("render/glres/GLAsyncLoadQueue.java");
        assertTrue(async.contains("GLFailLoad"));
        assertTrue(async.contains("drainLoadedFailed"));
        String loaded = src(
            "render/glres/textures/GLLoadedTexture.java");
        assertTrue("sidecar writes trigger eviction check",
            loaded.contains("maybeEvictDiskCache(false,"));
        String prim = src("render/drawable/DrawablePrim.java");
        assertTrue(prim.contains("tintAlphaZeroMask"));
        assertTrue(prim.contains("glowSourcePass"));
        String holder = src(
            "render/drawable/DrawableFaceTexture.java");
        assertTrue(holder.contains("WATCHDOG"));
        assertTrue(holder.contains("cancelStuckRequest"));
        String mgr = src("res/ResourceManager.java");
        assertTrue(mgr.contains("cancelStuckRequest"));
        // clean: no dev tool
        assertFalse(Files.exists(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + "ui/render/DevScan.java")));
        String activity = src("ui/render/WorldViewActivity.java");
        assertFalse(activity.contains("DevScan"));
        assertFalse(activity.contains("devScanButton"));
    }
}
