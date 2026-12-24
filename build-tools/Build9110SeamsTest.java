import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import com.lumiyaviewer.lumiya.res.textures.TextureCache;
import com.lumiyaviewer.lumiya.res.textures.TextureDiskCacheEvictor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.llsd.LLSDNode;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDArray;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDBinary;
import com.lumiyaviewer.lumiya.slproto.llsd.types.LLSDMap;
import com.lumiyaviewer.lumiya.slproto.prims.SLMaterialStore;

/* BUILD 9.110 seams: evictor emergency pass 3 +
 * blocked/nextEligible + caller backoff, PBR zero-yield
 * breaker / answered-no-128 terminal / selection probe /
 * queue cap, legacy unregister + diff metrics +
 * valid-envelope unanswered terminal + re-ask hygiene.
 * Rig only; device verdict pending. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class Build9110SeamsTest {
    private static String src(String p) throws Exception {
        return new String(Files.readAllBytes(Paths.get(
            "../app/src/main/java/com/lumiyaviewer/lumiya/"
            + p)), "UTF-8");
    }
    private static final long MIB = 1024L * 1024L;

    private static File writeSparse(File dir, String name,
            long bytes, long mtime) throws Exception {
        File f = new File(dir, name);
        RandomAccessFile raf =
            new RandomAccessFile(f, "rw");
        raf.setLength(bytes);
        raf.close();
        assertTrue(f.setLastModified(mtime));
        return f;
    }

    /* Touched working set: every file 2 min old (inside
     * grace and the 5 min pass-2 floor), 1.5x cap.
     * Pass 1/2 delete 0 (the scan's zero-delete passes);
     * pass 3 deletes oldest-first past 60 s to 0.95xcap,
     * temp names survive. */
    @Test public void evictorEmergencyPass3Severe()
            throws Exception {
        File base = Files.createTempDirectory("ev9110")
            .toFile();
        long now = System.currentTimeMillis();
        long cap = 100 * MIB;
        List<File> files = new ArrayList<>();
        for (int i = 0; i < 14; i++) {
            // i=0 oldest.
            files.add(writeSparse(base, "f" + i + ".raw",
                10 * MIB, now - 180_000L + i * 1000L));
        }
        File temp = writeSparse(base, "x.part-1",
            10 * MIB, now - 30_000L);
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(base), cap, now,
                15 * 60_000L);
        assertEquals(150 * MIB, r.bytesBefore);
        assertEquals(0, r.pass1Deleted);
        assertEquals(0, r.pass2Deleted);
        /* 9.118 intentional: only-copy deletions
         * stop at cap -- 150 -> 100 MiB in 5. */
        assertEquals(5, r.pass3Deleted);
        assertEquals(100 * MIB, r.bytesAfter);
        assertEquals(0, r.blockedBytes);
        assertEquals(0, r.nextEligibleMs);
        for (int i = 0; i < 5; i++) {
            assertFalse("oldest first " + i,
                files.get(i).exists());
        }
        for (int i = 5; i < 14; i++) {
            assertTrue(files.get(i).exists());
        }
        assertTrue("temp survives pass 3", temp.exists());
        // Severity/target seams at production cap.
        long prodCap =
            TextureDiskCacheEvictor.DEFAULT_CAP_BYTES;
        assertTrue(TextureDiskCacheEvictor
            .emergencyPass3Applies(
                prodCap + 197 * MIB, prodCap));
        assertFalse(TextureDiskCacheEvictor
            .emergencyPass3Applies(prodCap + 1, prodCap));
        /* 9.113 desk A intentional: target 0.95->0.90. */
        assertEquals((long) (prodCap * 0.90),
            TextureDiskCacheEvictor.emergencyTargetBytes(
                prodCap + 197 * MIB, prodCap));
        assertEquals((long)(prodCap*0.90), TextureDiskCacheEvictor
            .emergencyTargetBytes(
                prodCap + 40 * MIB, prodCap));
        /* 9.117 intentional: floor 60 s -> 150 s,
         * past the 120 s touch age-gate. */
        assertEquals(150_000L,
            TextureDiskCacheEvictor.EMERGENCY_FLOOR_MS);
    }

    /* Below the severity gate pass 3 stays out (C3
     * fresh-set protection), but blocked/nextEligible
     * report the 5 min floor instead of silence. */
    @Test public void evictorBelowSeverityBlocked()
            throws Exception {
        File base = Files.createTempDirectory("ev9110b")
            .toFile();
        long now = System.currentTimeMillis();
        long cap = 100 * MIB;
        long oldest = now - 180_000L;
        for (int i = 0; i < 11; i++) {
            writeSparse(base, "f" + i + ".raw", 10 * MIB,
                oldest + i * 1000L);
        }
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(base), cap, now,
                15 * 60_000L);
        assertEquals(0, r.filesDeleted);
        assertEquals(0, r.pass3Deleted);
        assertEquals(10 * MIB, r.blockedBytes);
        assertEquals(oldest
            + TextureDiskCacheEvictor.HARD_FLOOR_MS,
            r.nextEligibleMs);
    }

    /* Severe but everything inside the 60 s emergency
     * floor: deleted=0 with 60 s eligibility reported. */
    @Test public void evictorSevereAllInside60s()
            throws Exception {
        File base = Files.createTempDirectory("ev9110c")
            .toFile();
        long now = System.currentTimeMillis();
        long cap = 100 * MIB;
        long oldest = now - 30_000L;
        for (int i = 0; i < 14; i++) {
            writeSparse(base, "f" + i + ".raw", 10 * MIB,
                oldest + i * 1000L);
        }
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(base), cap, now,
                15 * 60_000L);
        assertEquals(0, r.filesDeleted);
        assertEquals(40 * MIB, r.blockedBytes);
        /* 9.112 cumulative eligibility: blocked 40MiB needs
         * 4x10MiB files, 4th eligible oldest+3s+60s floor. */
        /* 9.117: 150 s floor -> oldest+3s+150s. */
        assertEquals(oldest + 153_000L, r.nextEligibleMs);
    }

    /* Regressions: pass 2 ordinary overage still stops
     * at cap (no pass 3), pass 1 still recycles
     * grace-eligible files to the 85% target. */
    @Test public void evictorPass1Pass2Regressions()
            throws Exception {
        long now = System.currentTimeMillis();
        File base = Files.createTempDirectory("ev9110d")
            .toFile();
        for (int i = 0; i < 4; i++) {
            writeSparse(base, "f" + i + ".raw", 300,
                now - 10 * 60_000L - i * 1000L);
        }
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(base), 1000, now,
                15 * 60_000L);
        assertEquals(900, r.bytesAfter);
        assertEquals(1, r.pass2Deleted);
        assertEquals(0, r.pass3Deleted);
        assertEquals(0, r.blockedBytes);

        File base2 = Files.createTempDirectory("ev9110e")
            .toFile();
        for (int i = 0; i < 4; i++) {
            writeSparse(base2, "g" + i + ".raw", 300,
                now - 60 * 60_000L - i * 1000L);
        }
        TextureDiskCacheEvictor.Result r2 =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(base2), 1000, now,
                15 * 60_000L);
        /* 9.118 intentional: pass1 only-copy floor
         * is cap, not the 850 target (1200->900). */
        assertEquals(900, r2.bytesAfter);
        assertTrue(r2.pass1Deleted > 0);
        assertEquals(0, r2.pass3Deleted);
    }

    @Test public void evictCallerBackoffSeams()
            throws Exception {
        long now = 1_000_000L;
        // Retry delay clamp [5 s, 5 min], legacy 61 s
        // when no eligibility was reported.
        assertEquals(61_000L, TextureCache
            .evictRetryDelayMs(0L, now));
        assertEquals(5_000L, TextureCache
            .evictRetryDelayMs(now + 1_000L, now));
        assertEquals(120_000L, TextureCache
            .evictRetryDelayMs(now + 120_000L, now));
        assertEquals(300_000L, TextureCache
            .evictRetryDelayMs(now + 3_600_000L, now));
        // Zero-delete over-cap suppression until
        // eligibility, for byte/pending/timer only.
        long eligible = now + 180_000L;
        for (String trigger : new String[]{
                "byte", "pending", "timer"}) {
            assertFalse(trigger, TextureCache.shouldRunEvict(
                trigger, true, 0, now, eligible, now));
            assertTrue(trigger, TextureCache.shouldRunEvict(
                trigger, true, 0, eligible, eligible, now));
        }
        assertTrue("retry never suppressed",
            TextureCache.shouldRunEvict("retry", true, 0,
                now, eligible, now));
        assertTrue("force never suppressed",
            TextureCache.shouldRunEvict("force", true, 0,
                now, eligible, now));
        assertTrue("deleting pass does not suppress",
            TextureCache.shouldRunEvict("byte", true, 3,
                now, eligible, now));
        assertTrue("under cap does not suppress",
            TextureCache.shouldRunEvict("byte", false, 0,
                now, eligible, now));
        // No eligibility reported: 61 s from last pass.
        assertFalse(TextureCache.shouldRunEvict("byte",
            true, 0, now + 30_000L, 0L, now));
        assertTrue(TextureCache.shouldRunEvict("byte",
            true, 0, now + 61_000L, 0L, now));
        // Snapshot summary carries the new seam fields.
        File base = Files.createTempDirectory("ev9110f")
            .toFile();
        writeSparse(base, "f0.raw", 10 * MIB,
            now - 180_000L);
        TextureDiskCacheEvictor.Result r =
            TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(base), 100 * MIB,
                System.currentTimeMillis(), 15 * 60_000L);
        TextureCache.clearDiskEvictHistoryForTest();
        TextureCache.recordDiskEvictPassForTest(
            "byte", r, 1, System.currentTimeMillis());
        String summary = TextureCache
            .lastDiskEvictSnapshot().summary();
        assertTrue(summary, summary.contains("pass3Deleted="));
        assertTrue(summary, summary.contains("blockedBytes="));
        assertTrue(summary,
            summary.contains("nextEligibleMs="));
        TextureCache.clearDiskEvictHistoryForTest();
    }

    @Test public void pbrBreakerAndTerminalSeams() {
        // 9.113: route-aware reply classification; background
        // admission/drain seams deleted with the sweep.
        assertEquals("answered-no-128-terminal", SLAgentCircuit
            .pbrRecoveryStateName(SLAgentCircuit
                .pbrRecoveryStateAfterReply(false, true)));
        assertEquals("awaiting-reply", SLAgentCircuit
            .pbrRecoveryStateName(SLAgentCircuit
                .pbrRecoveryStateAfterReply(false, false)));
        assertEquals("landed", SLAgentCircuit
            .pbrRecoveryStateName(SLAgentCircuit
                .pbrRecoveryStateAfterReply(true, false)));
        assertFalse(SLAgentCircuit.pbrBreakerShouldOpen(127));
        assertTrue(SLAgentCircuit.pbrBreakerShouldOpen(128));
        long now = 1_000_000L;
        assertTrue(SLAgentCircuit
            .pbrSelectionProbeAllowed(0L, now));
        assertFalse(SLAgentCircuit
            .pbrSelectionProbeAllowed(now, now + 59_999L));
        assertTrue(SLAgentCircuit
            .pbrSelectionProbeAllowed(now, now + 60_000L));
        assertEquals(32, SLAgentCircuit.PBR_SELECTION_MAX_PRIMS);
    }

    @Test public void pbrWiring() throws Exception {
        String c = src("slproto/SLAgentCircuit.java");
        assertTrue(c.contains("pbrBreakerOpen"));
        assertTrue(c.contains("suppressedByBreaker="));
        assertTrue(c.contains("suppressedQueueCap="));
        assertTrue(c.contains("answeredSinceLanded="));
        assertTrue(c.contains("prunedTerminal="));
        assertFalse(c.contains("dropQueuedPbrBackground")); // 9.113 sweep deleted
        assertTrue(c.contains("resetPbrRecovery()"));
        assertFalse(c.contains(
            "java.util.LinkedHashSet<Integer>")); // 9.113 queue deleted
        assertFalse("pending queue is not an ArrayList",
            c.contains("pbrRecoveryPending =\n"
                + "            Collections.synchronizedList"));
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
        ByteArrayOutputStream raw =
            new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(raw);
        array.toBinary(dos); dos.flush();
        return new LLSDMap(new LLSDMap.LLSDMapEntry[]{
            new LLSDMap.LLSDMapEntry("Zipped",
                new LLSDBinary(SLMaterialStore.zip(
                    raw.toByteArray())))});
    }

    private static void awaitSummary(SLMaterialStore store,
            String needle, long timeoutMs)
            throws Exception {
        long deadline =
            System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            if (store.stateSummary().contains(needle)) {
                return;
            }
            Thread.sleep(25);
        }
        fail("summary never contained " + needle + ": "
            + store.stateSummary());
    }

    /* Unregister + honest metrics + diff-shaped
     * registration changes at store level. */
    @Test public void legacyUnregisterAndMetrics()
            throws Exception {
        SLMaterialStore store = SLMaterialStore.INSTANCE;
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID cId = UUID.randomUUID();
        /* BUILD 9.114: empty envelope (terminal
         * failure, refs retained) -- resolving here
         * would clear listener refs on notify and
         * make the census assertions racy. */
        store.installForTest((url, req) -> envelope());
        store.postThrottleMsForTest(0L);
        store.coalesceWindowMsForTest(0L);
        SLMaterialStore.MaterialListener l1 = () -> {};
        SLMaterialStore.MaterialListener l2 = () -> {};
        store.registerObject(l1, Arrays.asList(a, b));
        store.registerObject(l2, Arrays.asList(a));
        String s = store.stateSummary();
        assertTrue(s, s.contains("listenerIDs=2"));
        assertTrue(s, s.contains("liveListeners=3"));
        assertFalse(s, s.contains(" listeners="));
        assertEquals(2, store.liveListenerCountFor(a));
        // Diff {A,B} -> {B,C} for l1.
        store.unregisterObject(l1, Arrays.asList(a));
        store.registerObject(l1, Arrays.asList(cId));
        assertEquals(1, store.liveListenerCountFor(a));
        assertEquals(1, store.liveListenerCountFor(b));
        assertEquals(1, store.liveListenerCountFor(cId));
        s = store.stateSummary();
        assertTrue(s, s.contains("listenerIDs=3"));
        assertTrue(s, s.contains("liveListeners=3"));
        // Last listener off B drops the key.
        store.unregisterObject(l1, Arrays.asList(b));
        assertEquals(0, store.liveListenerCountFor(b));
        s = store.stateSummary();
        assertTrue(s, s.contains("listenerIDs=2"));
        assertTrue(s, s.contains("liveListeners=2"));
        // Re-register after unregister works.
        store.registerObject(l1, Arrays.asList(b));
        assertEquals(1, store.liveListenerCountFor(b));
        store.installForTest(null);
    }

    /* Valid empty envelope for a 1-ID batch: terminal
     * after exactly 1 POST (was 6), listener notified
     * once, TTL re-ask scheduled; an unregistered
     * listener is not notified and does not re-ask. */
    @Test public void legacyValidEnvelopeTerminal()
            throws Exception {
        assertEquals(0, SLMaterialStore
            .validEnvelopeUnansweredMaxRetries());
        assertEquals(0, SLMaterialStore
            .partialUnansweredMaxRetries());
        SLMaterialStore store = SLMaterialStore.INSTANCE;
        UUID unknown = UUID.randomUUID();
        store.installForTest((url, req) -> envelope());
        store.postThrottleMsForTest(0L);
        store.coalesceWindowMsForTest(0L);
        AtomicInteger notified = new AtomicInteger();
        SLMaterialStore.MaterialListener listener =
            () -> notified.incrementAndGet();
        store.registerObject(listener,
            Arrays.asList(unknown));
        awaitSummary(store, "failed=1", 6000);
        Thread.sleep(600);
        String s = store.stateSummary();
        assertTrue(s, s.contains("posts=1"));
        assertTrue(s, s.contains(
            "unanswered-all-exhausted=1"));
        assertEquals(1, notified.get());
        assertEquals(0, store.retryAttemptFor(unknown));
        // Unregister: TTL re-ask must not re-POST.
        store.unregisterObject(listener,
            Arrays.asList(unknown));
        assertEquals(0,
            store.liveListenerCountFor(unknown));
        store.failedTtlMsForTest(50L);
        store.scheduleTtlReaskForTest(unknown);
        Thread.sleep(500);
        s = store.stateSummary();
        assertTrue(s, s.contains("posts=1"));
        store.installForTest(null);
    }

    /* Transport failure still retries with backoff
     * (not terminal, retry attempt recorded). */
    @Test public void legacyTransportStillRetries()
            throws Exception {
        SLMaterialStore store = SLMaterialStore.INSTANCE;
        UUID id = UUID.randomUUID();
        store.installForTest((url, req) -> {
            throw new Exception("transport down");
        });
        store.postThrottleMsForTest(0L);
        store.coalesceWindowMsForTest(0L);
        SLMaterialStore.MaterialListener listener =
            () -> {};
        store.registerObject(listener, Arrays.asList(id));
        awaitSummary(store, "posts=1", 6000);
        Thread.sleep(300);
        String s = store.stateSummary();
        assertTrue(s, s.contains("failed=0"));
        assertEquals(1, store.retryAttemptFor(id));
        store.installForTest(null);
    }

    /* FIFO eviction of a failed ID clears its re-ask
     * cycle and retry attempt. */
    @Test public void legacyFailedEvictionHygiene()
            throws Exception {
        SLMaterialStore store = SLMaterialStore.INSTANCE;
        UUID id0 = UUID.randomUUID();
        store.installForTest((url, req) -> {
            throw new Exception("transport down");
        });
        store.postThrottleMsForTest(0L);
        store.coalesceWindowMsForTest(0L);
        SLMaterialStore.MaterialListener listener =
            () -> {};
        store.registerObject(listener, Arrays.asList(id0));
        awaitSummary(store, "posts=1", 6000);
        Thread.sleep(300);
        assertEquals(1, store.retryAttemptFor(id0));
        store.markFailedForTest(id0);
        store.scheduleTtlReaskForTest(id0);
        assertEquals(1, store.reaskCycleFor(id0));
        // Fill past MAX_FAILED (512): id0 evicted first.
        for (int i = 0; i < 512; i++) {
            store.markFailedForTest(UUID.randomUUID());
        }
        assertEquals(0, store.reaskCycleFor(id0));
        assertEquals(0, store.retryAttemptFor(id0));
        String s = store.stateSummary();
        assertTrue(s, s.contains("failed=512"));
        store.installForTest(null);
    }

    @Test public void legacyDiffAndDeathWiring()
            throws Exception {
        String oi = src("slproto/objects/SLObjectInfo.java");
        assertTrue(oi.contains("unregisterLegacyMaterials"));
        assertTrue(oi.contains(
            "SLMaterialStore.INSTANCE.unregisterObject("));
        assertTrue(oi.contains(
            "SLMaterialStore.INSTANCE.requestMaterials("));
        String pi = src("slproto/SLParcelInfo.java");
        assertTrue(pi.contains(
            "obj.unregisterLegacyMaterials()"));
        String ms = src("slproto/prims/SLMaterialStore.java");
        assertTrue(ms.contains("public final void "
            + "unregisterObject("));
        assertTrue(ms.contains("listenerIDs="));
        assertTrue(ms.contains("liveListeners="));
    }
}
