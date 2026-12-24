import org.junit.Test;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.res.executors.HTTPFetchExecutor;
import com.lumiyaviewer.lumiya.res.textures.*;
import java.io.File;
import java.nio.file.Files;
import java.util.*;

/* BUILD 9.112 cache hard-cap seams (cache desk):
 * latch state machine + scan replay, evictor wiring
 * through runEvictPass, estimate re-latch, HTTP pool
 * squeeze, admission truth table, derived gates,
 * latched retry/suppression, cumulative eligibility,
 * history hygiene. Instance-level deferred-drain
 * order/cancel/stale and setMaxTextureDownloads-while-
 * latched need a live TextureCompressedCache/
 * TextureCache singleton; those paths are covered by
 * the admitFetch/effectiveDownloadCap seams here and
 * the deferred counters in the dev scan. */
public class Build9112CacheSeamsTest {
    static final long CAP = 805306368L;

    /* Desk case 1: replay 9.111-dev passes 2-6 exact
     * bytesBefore/bytesAfter/pass3Deleted. 9.112 rule:
     * latch true after 2,3,4; false after 5 (0.9498xcap);
     * true after 6. BUILD 9.113 intentional change:
     * clear threshold 0.95 -> 0.90xcap (cache desk A),
     * so pass 5 ending at 0.9498xcap now KEEPS the
     * latch -- expect true at every step. The 9.111
     * rule gives false at every step -- pinned too. */
    @Test public void scanReplayLatch() {
        long[][] passes = {
            {932025490L, 804964357L, 0},
            {993561252L, 800987701L, 0},
            {967252586L, 804748902L, 159},
            {1010934003L, 764842205L, 1829},
            {827919754L, 827919754L, 0},
        };
        boolean[] expect = {true, true, true, true, true};
        boolean latch = false;
        boolean oldLatch = false;
        for (int i = 0; i < passes.length; i++) {
            long before = passes[i][0];
            long after = passes[i][1];
            int p3 = (int) passes[i][2];
            latch = TextureCache.nextEmergencyLatched(
                    latch, before, after, p3, CAP);
            assertEquals("pass " + (i + 2), expect[i], latch);
            /* 9.111 rule, verbatim shape. */
            if (after > CAP && (p3 > 0
                    || TextureDiskCacheEvictor
                            .emergencyPass3Applies(
                                    before, CAP))) {
                oldLatch = true;
            } else if (after <= CAP) {
                oldLatch = false;
            }
            assertFalse("old rule pass " + (i + 2), oldLatch);
        }
        /* Between 0.90xcap and cap, no emergency: keep
         * prior state either way. */
        long mid = (long) (CAP * 0.97);
        assertTrue(TextureCache.nextEmergencyLatched(
                true, mid, mid, 0, CAP));
        assertFalse(TextureCache.nextEmergencyLatched(
                false, mid, mid, 0, CAP));
        /* Clear threshold is exactly 0.90xcap (9.113). */
        long clear = (long) (CAP * 0.90);
        assertFalse(TextureCache.nextEmergencyLatched(
                true, CAP * 2, clear, 5, CAP));
        assertTrue(TextureCache.nextEmergencyLatched(
                true, CAP * 2, clear + 1, 0, CAP));
    }

    /* Desk case 3: estimate re-latch. */
    @Test public void estimateRelatch() {
        assertFalse(TextureCache.latchOnEstimate(
                false, CAP - 1, CAP));
        assertTrue(TextureCache.latchOnEstimate(
                false, CAP, CAP));
        assertTrue(TextureCache.latchOnEstimate(
                true, 0L, CAP));
    }

    private File fixture(int files, int bytesEach,
            long ageMs) throws Exception {
        File dir = Files.createTempDirectory("ev9112")
                .toFile();
        long now = System.currentTimeMillis();
        for (int i = 0; i < files; i++) {
            File f = new File(dir, String.format(
                    "00000000-0000-0000-0000-%012d.jp2", i));
            Files.write(f.toPath(), new byte[bytesEach]);
            f.setLastModified(now - ageMs);
        }
        return dir;
    }

    /* Desk case 2: wiring, not just seam. Files aged
     * 180 s sit in the 150 s emergency pool (9.117) but inside
     * the 5 min hard floor. */
    @Test public void latchedWiringDeletes()
            throws Exception {
        long now = System.currentTimeMillis();
        /* Latched, cap+1000 scaled (pass-6 shape):
         * pass 3 deletes to <=0.90xcap (9.113), latch
         * clears. */
        TextureCache.clearDiskEvictHistoryForTest();
        TextureCache.emergencyLatched = true;
        File dir = fixture(10, 1000, 180_000L);
        TextureDiskCacheEvictor.Result r =
                TextureCache.runEvictPass(
                        Arrays.asList(dir), "byte",
                        9000L, 900_000L, now);
        assertTrue("pass3Deleted=" + r.pass3Deleted,
                r.pass3Deleted > 0);
        /* 9.120 intentional: latched purge floor
         * 0.90xcap (8100) deletes to 8000 and the
         * latch clears. */
        assertEquals(8000L, r.bytesAfter);
        assertFalse(TextureCache.emergencyLatched);

        /* Same fixture unlatched: zero-delete (pass 6
         * reproduction), and ending over cap now SETS
         * the latch. */
        TextureCache.clearDiskEvictHistoryForTest();
        File dir2 = fixture(10, 1000, 180_000L);
        TextureDiskCacheEvictor.Result r2 =
                TextureCache.runEvictPass(
                        Arrays.asList(dir2), "byte",
                        9000L, 900_000L, now);
        assertEquals(0, r2.filesDeleted);
        assertEquals(10000L, r2.bytesAfter);
        assertTrue(TextureCache.emergencyLatched);
        assertTrue(r2.blockedBytes > 0L);
        assertTrue(r2.nextEligibleMs > 0L);

        /* Latched start at 0.97xcap converges to
         * <=0.90xcap (outer gate, 9.113); unlatched
         * does nothing. */
        TextureCache.clearDiskEvictHistoryForTest();
        TextureCache.emergencyLatched = true;
        File dir3 = fixture(97, 100, 180_000L);
        TextureDiskCacheEvictor.Result r3 =
                TextureCache.runEvictPass(
                        Arrays.asList(dir3), "byte",
                        10000L, 900_000L, now);
        /* 9.120 intentional: latched at 0.97xcap
         * purge floor 0.90xcap converges (7 files),
         * latch can clear. */
        assertEquals(7, r3.filesDeleted);
        assertEquals(9000L, r3.bytesAfter);

        TextureCache.clearDiskEvictHistoryForTest();
        File dir4 = fixture(97, 100, 180_000L);
        TextureDiskCacheEvictor.Result r4 =
                TextureCache.runEvictPass(
                        Arrays.asList(dir4), "byte",
                        10000L, 900_000L, now);
        assertEquals(0, r4.filesDeleted);
        assertEquals(9700L, r4.bytesAfter);
        assertFalse(TextureCache.emergencyLatched);
        TextureCache.clearDiskEvictHistoryForTest();
    }

    /* Desk case 4 (seam composition): latched
     * effective cap is 4 and resizing the HTTP pool
     * to it sticks in both directions. */
    @Test public void httpPoolSqueeze() {
        /* 9.120 intentional: latched squeeze 8 -> 16. */
        assertEquals(16, TextureCompressedCache
                .effectiveDownloadCap(128, 0, true));
        assertEquals(32, TextureCompressedCache /* 9.119 intentional: concurrency ceiling */
                .effectiveDownloadCap(128, 0, false));
        HTTPFetchExecutor pool =
                HTTPFetchExecutor.INSTANCE.getInstance();
        int origCore = pool.getCorePoolSize();
        int origMax = pool.getMaximumPoolSize();
        try {
            TextureCompressedCache.resizeHttpPool(
                    TextureCompressedCache
                            .effectiveDownloadCap(128, 0, true));
            assertEquals(16, pool.getCorePoolSize());
            assertEquals(16, pool.getMaximumPoolSize());
            /* Settings touch to 128 while latched still
             * computes effective 4 (setMaxTextureDownloads
             * applies effective, never the raw cap). */
            TextureCompressedCache.resizeHttpPool(
                    TextureCompressedCache
                            .effectiveDownloadCap(128, 0, true));
            assertEquals(16, pool.getMaximumPoolSize());
            /* 9.119 intentional: resize clamps to 32. */
            TextureCompressedCache.resizeHttpPool(128);
            assertEquals(32, pool.getCorePoolSize());
            assertEquals(32, pool.getMaximumPoolSize());
        } finally {
            TextureCompressedCache.resizeHttpPool(
                    Math.max(origCore, origMax));
        }
    }

    /* Desk case 5: admission truth table. */
    @Test public void admissionTable() {
        long mib = 1024L * 1024L;
        /* Bypass (baked/sculpt/selected) always admits. */
        assertTrue(TextureCompressedCache.admitFetch(
                true, CAP + 100 * mib, CAP, true, false));
        /* Close admits to cap+32MiB ceiling. */
        assertTrue(TextureCompressedCache.admitFetch(
                true, CAP + 31 * mib, CAP, false, true));
        assertFalse(TextureCompressedCache.admitFetch(
                true, CAP + 33 * mib, CAP, false, true));
        /* Medium/far/unseen defer latched at cap,
         * admit under cap or unlatched. */
        assertFalse(TextureCompressedCache.admitFetch(
                true, CAP, CAP, false, false));
        assertTrue(TextureCompressedCache.admitFetch(
                true, CAP - 1, CAP, false, false));
        assertTrue(TextureCompressedCache.admitFetch(
                false, CAP + 100 * mib, CAP, false, false));
    }

    /* Desk case 6: derived gates + raw accounting. */
    @Test public void derivedGates() {
        assertFalse(TextureCache.mayWriteSidecar(true, true));
        assertTrue(TextureCache.mayWriteSidecar(true, false));
        assertFalse(TextureCache.mayWriteSidecar(false, false));
        assertEquals(0L, TextureCache.derivedCommittedBytes(
                false, 12345L));
        assertEquals(12345L,
                TextureCache.derivedCommittedBytes(
                        true, 12345L));
    }

    /* Desk case 7: latched retry/suppression +
     * cumulative eligibility. */
    @Test public void retryAndCumulative() {
        long now = 1_000_000L;
        assertTrue(TextureCache.evictRetryDelayMs(
                now + 214_000L, now, true) <= 160_000L); /* 9.117 clamp */
        assertEquals(214_000L, TextureCache
                .evictRetryDelayMs(now + 214_000L, now, false));
        assertEquals(214_000L, TextureCache
                .evictRetryDelayMs(now + 214_000L, now));
        long last = now;
        /* 9.117: latched eligibility clamp 160 s. */
        assertTrue(TextureCache.shouldRunEvict("byte",
                true, 0, last + 161_000L, last + 214_000L,
                last, true));
        assertFalse(TextureCache.shouldRunEvict("byte",
                true, 0, last + 161_000L, last + 214_000L,
                last, false));
        /* Need reached only at third file. */
        List<long[]> eligible = Arrays.asList(
                new long[]{now + 30_000L, 100L},
                new long[]{now + 10_000L, 100L},
                new long[]{now + 20_000L, 100L});
        assertEquals(now + 30_000L, TextureDiskCacheEvictor
                .cumulativeEligibleMs(eligible, 250L));
        assertEquals(now + 10_000L, TextureDiskCacheEvictor
                .cumulativeEligibleMs(eligible, 100L));
        /* Unreachable need -> last eligibleAt; empty -> 0. */
        assertEquals(now + 30_000L, TextureDiskCacheEvictor
                .cumulativeEligibleMs(eligible, 10_000L));
        assertEquals(0L, TextureDiskCacheEvictor
                .cumulativeEligibleMs(
                        Collections.<long[]>emptyList(), 1L));
    }

    /* Desk case 8: history hygiene + scan field. */
    @Test public void historyHygiene() {
        TextureCache.emergencyLatched = true;
        TextureCache.clearDiskEvictHistoryForTest();
        assertFalse(TextureCache.emergencyLatched);
        assertTrue(TextureCache.diskEvictHistorySummary()
                .contains("emergencyLatched="));
    }
}
