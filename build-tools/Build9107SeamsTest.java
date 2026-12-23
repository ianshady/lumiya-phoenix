import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import com.lumiyaviewer.lumiya.render.drawable.DrawableFaceTexture;
import com.lumiyaviewer.lumiya.res.executors.Startable;
import com.lumiyaviewer.lumiya.res.executors.StartingExecutor;
import com.lumiyaviewer.lumiya.res.executors.WeakExecutor;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.res.textures.TextureDiskCacheEvictor;
import com.lumiyaviewer.lumiya.res.textures.TexturePriorityHints;
import com.lumiyaviewer.lumiya.slproto.llsd.*;
import com.lumiyaviewer.lumiya.slproto.llsd.types.*;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectInfo;
import com.lumiyaviewer.lumiya.slproto.prims.*;
import com.lumiyaviewer.lumiya.utils.HasPriority;

/* BUILD 9.107 seams: decode backlog F1 ordered hint-aware
 * gate + decompressor FIFO, F2 watchdog saturation guard,
 * F3 stale-demand expiry, F0 scanner fields (clean seams),
 * cache evict atomic history/cumulative/per-reason counters
 * + scanner roots, legacy TTL re-ask with live listeners +
 * split unanswered reasons, PBR census typed seam, focal
 * scanner seam. Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9107SeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
    private static final UUID A =
        UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final UUID B =
        UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

    static final class Fake implements Startable, HasPriority {
        final String name; final int prio;
        final List<String> started;
        boolean stale; boolean staleCalled;
        Fake(String n, int p, List<String> s) {
            name = n; prio = p; started = s;
        }
        public void start() { started.add(name); }
        public int getPriority() { return prio; }
        public boolean isStaleDemand() { return stale; }
        public void onStaleDemand() { staleCalled = true; }
    }

    @Test public void gatePriorityFifoAging() {
        List<String> started =
            Collections.synchronizedList(new ArrayList<>());
        StartingExecutor gate = new StartingExecutor(1);
        Fake blocker = new Fake("blocker", 7, started);
        gate.queueRequest(blocker);
        assertEquals(1, gate.activeCount());
        Fake far = new Fake("far", 6, started);
        Fake close1 = new Fake("close1", 4, started);
        Fake sel = new Fake("selected", 3, started);
        Fake med = new Fake("medium", 5, started);
        Fake close2 = new Fake("close2", 4, started);
        gate.queueRequest(far); gate.queueRequest(close1);
        gate.queueRequest(sel); gate.queueRequest(med);
        gate.queueRequest(close2);
        // BUILD 9.108: selected (prio<=3) bypasses a full
        // gate (bounded cap+4), so it starts immediately.
        assertEquals(4, gate.waitingCount());
        assertFalse(gate.isPaused());
        assertEquals(Arrays.asList("blocker", "selected"),
                new ArrayList<>(started));
        gate.completeRequest(blocker);
        gate.completeRequest(sel);
        gate.completeRequest(close1);
        gate.completeRequest(close2);
        gate.completeRequest(med);
        assertEquals(Arrays.asList("blocker", "selected",
                "close1", "close2", "medium", "far"),
                new ArrayList<>(started));
        // Aging: far/unseen promote, never past selected(3)
        // floor for decode priorities; sculpt/baked stay.
        assertEquals(6, StartingExecutor.effectivePriority(6, 0));
        assertTrue(StartingExecutor.effectivePriority(6, 180_000)
                < 6);
        assertTrue(StartingExecutor.effectivePriority(7, 600_000)
                >= 3);
        assertEquals(1, StartingExecutor.effectivePriority(1, 600_000));
    }

    @Test public void gateStaleDemandExpiry() {
        List<String> started =
            Collections.synchronizedList(new ArrayList<>());
        StartingExecutor gate = new StartingExecutor(1);
        Fake blocker = new Fake("blocker", 3, started);
        gate.queueRequest(blocker);
        Fake stale = new Fake("stale", 3, started);
        stale.stale = true;
        Fake live = new Fake("live", 7, started);
        gate.queueRequest(stale); gate.queueRequest(live);
        gate.completeRequest(blocker);
        assertTrue("stale cancelled once, not started",
                stale.staleCalled && !started.contains("stale"));
        assertTrue(started.contains("live"));
        assertEquals(1L, gate.staleExpiredCount());
        // Pure stale policy: Prim, no live hint, old, not
        // selected/intermediate; exemptions hold.
        assertTrue(TexturePriorityHints.staleDemand(
                false, false, 200_000L, false));
        assertFalse(TexturePriorityHints.staleDemand(
                true, false, 200_000L, false));
        assertFalse(TexturePriorityHints.staleDemand(
                false, true, 200_000L, false));
        assertFalse(TexturePriorityHints.staleDemand(
                false, false, 200_000L, true));
        assertFalse(TexturePriorityHints.staleDemand(
                false, false, 30_000L, false));
    }

    @Test public void decodePriorityFromHints() {
        TexturePriorityHints.clearForTest();
        assertEquals(7, TexturePriorityHints.decodePriority(A));
        TexturePriorityHints.noteVisible(A, 100f);
        assertEquals(6, TexturePriorityHints.decodePriority(A));
        TexturePriorityHints.noteVisible(A, 30f);
        assertEquals(5, TexturePriorityHints.decodePriority(A));
        TexturePriorityHints.noteVisible(A, 5f);
        assertEquals(4, TexturePriorityHints.decodePriority(A));
        TexturePriorityHints.noteSelected(A);
        assertEquals(3, TexturePriorityHints.decodePriority(A));
        TexturePriorityHints.clearForTest();
    }

    @Test public void watchdogSaturationGuard() {
        // Stranded (queue shallow): 120 s still recovers.
        assertFalse(DrawableFaceTexture.watchdogShouldCancel(
                60_000L, 0));
        assertTrue(DrawableFaceTexture.watchdogShouldCancel(
                121_000L, 0));
        assertTrue(DrawableFaceTexture.watchdogShouldCancel(
                122_000L, 4));
        // Saturated (1178 pending scan): legit queueing
        // must not cancel at 120-240 s.
        assertFalse(DrawableFaceTexture.watchdogShouldCancel(
                240_000L, 1178));
        // Absolute bound still recovers a dead chain.
        assertTrue(DrawableFaceTexture.watchdogShouldCancel(
                900_000L, 1178));
    }

    @Test public void decompressorFifoTiebreak() throws Exception {
        String s = src("res/executors/WeakExecutor.java");
        assertTrue(s.contains("sequence"));
        assertTrue(s.contains("Long.compare"));
        String tc = src("res/textures/TextureCache.java");
        // HQ inherits bucket, no flat-lowest 4; load request
        // carries priority into the gate too.
        assertFalse(tc.contains("canBeLowQuality(params) && this.lowQualityDone) {\n                return 4;"));
        assertTrue(tc.contains("decodePriority"));
        assertTrue(tc.contains(
            "class TextureLoadRequest extends ResourceRequest<DrawableTextureParams, OpenJPEG> implements Runnable, Startable, ResourceConsumer, HasPriority"));
    }

    @Test public void evictHistoryCumulativeReasons() throws Exception {
        TextureCache.clearDiskEvictHistoryForTest();
        File root = Files.createTempDirectory("evict9107")
                .toFile();
        try {
            long now = System.currentTimeMillis();
            // Over-cap deleting pass, then quiet pass: the
            // deleting pass must remain visible (110 MB
            // vanished / deleted=0 conviction).
            for (int i = 0; i < 4; i++) {
                File f = new File(root, "f" + i + ".jp2");
                Files.write(f.toPath(), new byte[1000]);
                f.setLastModified(now - 3_600_000L - i * 1000L);
            }
            TextureDiskCacheEvictor.Result r1 =
                TextureDiskCacheEvictor.evictIfNeeded(
                    Arrays.asList(root), 2000L, now,
                    TextureDiskCacheEvictor.DEFAULT_GRACE_MS);
            assertTrue(r1.filesDeleted > 0);
            assertTrue(r1.bytesDeleted > 0);
            assertEquals(r1.filesScanned, 4);
            TextureCache.recordDiskEvictPassForTest(
                    "byte", r1, 1, now);
            TextureDiskCacheEvictor.Result r2 =
                TextureDiskCacheEvictor.evictIfNeeded(
                    Arrays.asList(root), 1_000_000L, now,
                    TextureDiskCacheEvictor.DEFAULT_GRACE_MS);
            assertEquals(0, r2.filesDeleted);
            TextureCache.recordDiskEvictPassForTest(
                    "timer", r2, 1, now + 1000L);
            String hist = TextureCache.diskEvictHistorySummary();
            assertTrue(hist, hist.contains("passes=2"));
            assertTrue(hist, hist.contains(
                    "cumulativeDeleted=" + r1.filesDeleted));
            assertTrue(hist, hist.contains("trigger=byte"));
            assertTrue(hist, hist.contains("trigger=timer"));
            // Atomic snapshot: last pass is the quiet one,
            // history still shows the deleting one.
            assertEquals(0, TextureCache
                    .lastDiskEvictSnapshot().deleted);
            assertEquals(2L, TextureCache
                    .lastDiskEvictSnapshot().sequence);
            // Per-reason deleter counters.
            TextureCache.noteCacheDelete("raw-invalid", 123L);
            TextureCache.noteCacheDelete("raw-invalid", 7L);
            TextureCache.noteCacheDelete("refresh", 50L);
            String reasons =
                TextureCache.cacheDeleteReasonSummary();
            assertTrue(reasons, reasons.contains(
                    "raw-invalid files=2 bytes=130"));
            assertTrue(reasons, reasons.contains(
                    "refresh files=1 bytes=50"));
            assertTrue(reasons, reasons.contains("evictor"));
        } finally {
            for (File f : root.listFiles()) f.delete();
            root.delete();
            TextureCache.clearDiskEvictHistoryForTest();
        }
        // Scanner roots seam exists and is the evictor list.
        String tc = src("res/textures/TextureCache.java");
        assertTrue(tc.contains("diskCacheRoots()"));
        assertTrue(tc.contains("DISK_EVICT_MIN_INTERVAL_MS"));
    }

    private static LLSDNode envelope(Object... idMat)
            throws Exception {
        LLSDArray array = new LLSDArray();
        for (int i = 0; i < idMat.length; i += 2) {
            LLSDMap entry = new LLSDMap(
                new LLSDMap.LLSDMapEntry[]{
                    new LLSDMap.LLSDMapEntry("ID",
                        new LLSDBinary(SLMaterialStore
                            .uuidBytes((UUID) idMat[i]))),
                    new LLSDMap.LLSDMapEntry("Material",
                        (LLSDNode) idMat[i + 1])});
            array.add(entry);
        }
        ByteArrayOutputStream raw = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(raw);
        array.toBinary(dos); dos.flush();
        return new LLSDMap(new LLSDMap.LLSDMapEntry[]{
            new LLSDMap.LLSDMapEntry("Zipped",
                new LLSDBinary(SLMaterialStore.zip(
                    raw.toByteArray())))});
    }

    @Test public void legacyTtlReaskLiveListeners()
            throws Exception {
        SLMaterialStore store = SLMaterialStore.INSTANCE;
        final List<UUID> posts =
            Collections.synchronizedList(new ArrayList<>());
        final boolean[] answer = {false};
        store.installForTest((url, req) -> {
            posts.add(A);
            return answer[0]
                ? envelope(A, new LLSDMap(
                      new LLSDMap.LLSDMapEntry[0]))
                : envelope();
        });
        store.postThrottleMsForTest(0L);
        store.failedTtlMsForTest(300L);
        final int[] notified = {0};
        SLMaterialStore.MaterialListener listener =
            () -> notified[0]++;
        store.registerObject(listener, Arrays.asList(A));
        // Exhaust: initial + retries is slow; instead mark
        // failed directly with live listener and let the
        // TTL re-ask fire on its own (no new register).
        store.markFailedForTest(A);
        store.scheduleTtlReaskForTest(A);
        answer[0] = true;
        long deadline = System.currentTimeMillis() + 6000;
        while (!store.isResolved(A)
                && System.currentTimeMillis() < deadline) {
            Thread.sleep(25);
        }
        assertTrue("TTL re-ask resolved without re-register",
                store.isResolved(A));
        assertFalse(store.isFailed(A));
        assertTrue(notified[0] > 0);
        store.installForTest(null);
    }

    @Test public void legacySplitReasons() throws Exception {
        String s = src("slproto/prims/SLMaterialStore.java");
        assertTrue(s.contains("unanswered-all-exhausted"));
        assertTrue(s.contains("unanswered-partial-exhausted"));
        assertTrue(s.contains("parse-dropped"));
        assertTrue(s.contains("failedIdSummary"));
        // No duplicate pendingRetry mislabel.
        assertFalse(s.contains("\" pendingRetry=\" + retries.size()"));
    }

    @Test public void pbrCensusTypedSeam() throws Exception {
        String parcel = src("slproto/SLParcelInfo.java");
        assertTrue(parcel.contains("pbrCensusSummary()"));
        assertTrue(parcel.contains("nullMap="));
        assertTrue(parcel.contains("lastDeliveryRoute"));
        // Census on empty parcel prints, never unavailable.
        com.lumiyaviewer.lumiya.slproto.SLParcelInfo p =
            new com.lumiyaviewer.lumiya.slproto.SLParcelInfo();
        String c = p.pbrCensusSummary();
        assertTrue(c, c.contains("objects=0"));
        assertTrue(c, c.contains("distinctPbrIDs=0"));
    }

    static final class FakeEntry implements
            com.lumiyaviewer.lumiya.utils.InlineListEntry<FakeEntry> {
        com.lumiyaviewer.lumiya.utils.InlineList<FakeEntry> list;
        FakeEntry next, prev;
        public com.lumiyaviewer.lumiya.utils.InlineList<FakeEntry> getList() { return list; }
        public FakeEntry getNext() { return next; }
        public FakeEntry getPrev() { return prev; }
        public void requestEntryRemoval() {}
        public void setList(com.lumiyaviewer.lumiya.utils.InlineList<FakeEntry> l) { list = l; }
        public void setNext(FakeEntry n) { next = n; }
        public void setPrev(FakeEntry p) { prev = p; }
    }

    /* Vanishing/clothes conviction: PrimCompute spun in
     * SpatialTreeNode.shrinkBoundingBox entry walk,
     * queue 347->506, completed frozen. Entry moves
     * between spatial node and attachment list were
     * unsynchronized; concurrent moves create a cycle. */
    @Test public void inlineListConcurrentMovesNoCycle()
            throws Exception {
        final com.lumiyaviewer.lumiya.utils.InlineList<FakeEntry>
                a = new com.lumiyaviewer.lumiya.utils.InlineList<>();
        final com.lumiyaviewer.lumiya.utils.InlineList<FakeEntry>
                b = new com.lumiyaviewer.lumiya.utils.InlineList<>();
        final FakeEntry[] entries = new FakeEntry[32];
        for (int i = 0; i < entries.length; i++) {
            entries[i] = new FakeEntry();
            a.addEntry(entries[i]);
        }
        Thread[] threads = new Thread[4];
        for (int t = 0; t < threads.length; t++) {
            final int seed = t;
            threads[t] = new Thread(() -> {
                java.util.Random r =
                        new java.util.Random(seed);
                for (int i = 0; i < 20000; i++) {
                    FakeEntry e = entries[r.nextInt(
                            entries.length)];
                    if (r.nextBoolean()) a.addEntry(e);
                    else b.addEntry(e);
                }
            });
        }
        for (Thread t : threads) t.start();
        for (Thread t : threads) {
            t.join(15000);
            assertFalse("move thread stuck", t.isAlive());
        }
        int total = 0;
        for (com.lumiyaviewer.lumiya.utils.InlineList<FakeEntry> l
                : Arrays.asList(a, b)) {
            java.util.Set<FakeEntry> seen =
                    Collections.newSetFromMap(
                            new java.util.IdentityHashMap<>());
            for (FakeEntry e = l.getFirst(); e != null;
                    e = e.getNext()) {
                assertTrue("cycle in inline list",
                        seen.add(e));
                assertSame(l, e.getList());
                total++;
            }
        }
        assertEquals(entries.length, total);
        String node = src("render/spatial/SpatialTreeNode.java");
        assertTrue(node.contains("cycleGuard"));
        String il = src("utils/InlineList.java");
        assertTrue(il.contains("GLOBAL_LOCK"));
    }

    @Test public void focalAndScannerSeams() throws Exception {
        String tc = src("res/textures/TextureCache.java");
        assertTrue(tc.contains("decodeQueueSummary()"));
        assertTrue(tc.contains("gateWaiting="));
        assertTrue(tc.contains("decompressorQueued="));
        assertTrue(tc.contains("oldestPendingSummary"));
        String rm = src("res/ResourceManager.java");
        assertTrue(rm.contains("pendingSnapshot"));
        // Clean tree: no dev strings in new seams.
        assertFalse(tc.contains("DevScan"));
        assertFalse(tc.contains("lumiya-dev-scans"));
    }
}
