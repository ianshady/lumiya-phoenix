import org.junit.Test;
import static org.junit.Assert.*;
import com.lumiyaviewer.lumiya.render.tex.TextureClass;
import com.lumiyaviewer.lumiya.res.textures.*;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.util.*;

/* BUILD 9.113 cache thrash seams (cache desk A-D):
 * A emergency target 0.95 -> 0.90xcap (latch clear
 * follows, one constant); B batching floor while
 * latched with severe escape; C pressure dwell
 * braking refill (admission/download/derived);
 * D tiered fresh-pool eviction protecting live and
 * only-copy bundles + recency registry.
 * Instance-level drain order/cancel/stale and
 * setMaxTextureDownloads need a live
 * TextureCompressedCache singleton; those paths are
 * covered by the admitFetch/effectiveDownloadCap
 * seams here (drain re-checks admitFetchNow per
 * entry, unchanged) and the dev-scan counters.
 * Commits are never blocked by any seam below. */
public class Build9113CacheSeamsTest {
    static final long CAP = 805306368L;
    static final long MIB = 1024L * 1024L;

    private File sparse(File dir, String name, long bytes,
            long mtime) throws Exception {
        File f = new File(dir, name);
        f.getParentFile().mkdirs();
        RandomAccessFile raf =
                new RandomAccessFile(f, "rw");
        raf.setLength(bytes);
        raf.close();
        assertTrue(f.setLastModified(mtime));
        return f;
    }

    /* Desk case 1: 9.112 scan replay at 0.90. Passes
     * ending at 755.9-765.0 MB (0.95xcap settle) keep
     * the latch; clear only at <=724.8 MB (0.90xcap).
     * Pressure refreshed on pass3>0 stays active
     * through the 3-18 s refill gaps. */
    @Test public void scanReplayLatchAndPressure()
            throws Exception {
        long settle = (long) (CAP * 0.95); /* 765.0 MB */
        boolean latch = true;
        double[] aftersMb = {764.7, 764.8, 765.0, 763.1,
                764.5, 764.9, 755.9, 765.0};
        for (double mb : aftersMb) {
            long after = (long) (mb * 1000.0 * 1000.0);
            latch = TextureCache.nextEmergencyLatched(
                    latch, CAP + 40_000_000L, after, 200, CAP);
            assertTrue("after=" + mb, latch);
        }
        assertTrue(TextureCache.nextEmergencyLatched(
                true, CAP * 2, settle, 5, CAP));
        long clear = (long) (CAP * 0.90); /* 724.8 MB */
        assertEquals(clear, TextureDiskCacheEvictor
                .emergencyTargetBytes(CAP, CAP));
        assertFalse(TextureCache.nextEmergencyLatched(
                true, CAP * 2, clear, 5, CAP));
        assertTrue(TextureCache.nextEmergencyLatched(
                true, CAP * 2, clear + 1, 0, CAP));

        /* Pressure dwell seam: active through refill
         * gaps, expires by time only. */
        long t0 = 1_000_000L;
        long until = t0
                + TextureCache.CACHE_PRESSURE_DWELL_MS;
        assertTrue(TextureCache.cachePressureActive(
                t0 + 3_100L, until));
        assertTrue(TextureCache.cachePressureActive(
                t0 + 18_000L, until));
        assertFalse(TextureCache.cachePressureActive(
                until + 1L, until));
        assertFalse(TextureCache.cachePressureActive(
                t0, 0L));

        /* Wiring: a pass-3-deleting pass refreshes
         * pressure (recordDiskEvictPass), even though
         * the latch clears at the target. */
        TextureCache.clearDiskEvictHistoryForTest();
        TexturePriorityHints.clearForTest();
        TextureCache.emergencyLatched = true;
        File dir = Files.createTempDirectory("ev9113p")
                .toFile();
        long now = System.currentTimeMillis();
        for (int i = 0; i < 10; i++) {
            sparse(dir, String.format(
                    "00000000-0000-0000-0000-%012d.jp2", i),
                    1000L, now - 180_000L);
        }
        TextureDiskCacheEvictor.Result r =
                TextureCache.runEvictPass(
                        Arrays.asList(dir), "byte",
                        9000L, 900_000L, now);
        assertTrue(r.pass3Deleted > 0);
        /* 9.120 intentional: latched purge floor
         * 0.90xcap clears the latch; pressure still
         * refreshes. */
        assertFalse(TextureCache.emergencyLatched);
        assertTrue(TextureCache.cachePressureActive());
        assertTrue(TextureCache.cachePressureUntilMs
                > now + 80_000L);
        TextureCache.clearDiskEvictHistoryForTest();
        assertEquals(0L, TextureCache.cachePressureUntilMs);
        assertFalse(TextureCache.cachePressureActive());
    }

    /* Desk case 2: fresh pool only (151-300 s, 9.117 floor), latched
     * deletes to <=0.90xcap with pass1=0; unlatched
     * moderate overage keeps the pass-3 severity gate. */
    @Test public void evictorFreshPoolTo090()
            throws Exception {
        long now = System.currentTimeMillis();
        long cap = 100 * MIB;
        File dir = Files.createTempDirectory("ev9113a")
                .toFile();
        for (int i = 0; i < 14; i++) {
            sparse(dir, String.format(
                    "11111111-0000-0000-0000-%012d.jp2", i),
                    10 * MIB, now - 180_000L + i * 1000L);
        }
        File temp = sparse(dir, "x.part-1", 10 * MIB,
                now - 180_000L);
        TextureDiskCacheEvictor.Result r =
                TextureDiskCacheEvictor.evictIfNeeded(
                        Arrays.asList(dir), cap, now,
                        900_000L, true, null);
        assertEquals(150 * MIB, r.bytesBefore);
        assertEquals(0, r.pass1Deleted);
        assertEquals(0, r.pass2Deleted);
        assertTrue("pass3=" + r.pass3Deleted,
                r.pass3Deleted > 0);
        /* 9.120 intentional: latched only-copy jp2
         * purge floor is 0.90xcap (Firestorm purge
         * shape), reaching the latch-clear line. */
        assertEquals(90 * MIB, r.bytesAfter);
        assertEquals(10 * MIB, r.tempBytesBefore);
        assertTrue("temp survives", temp.exists());

        /* Unlatched, +10 MiB over: below severity gate,
         * pass 3 stays out (unchanged from 9.112). */
        File dir2 = Files.createTempDirectory("ev9113b")
                .toFile();
        for (int i = 0; i < 11; i++) {
            sparse(dir2, String.format(
                    "22222222-0000-0000-0000-%012d.jp2", i),
                    10 * MIB, now - 180_000L + i * 1000L);
        }
        TextureDiskCacheEvictor.Result r2 =
                TextureDiskCacheEvictor.evictIfNeeded(
                        Arrays.asList(dir2), cap, now,
                        900_000L, false, null);
        assertEquals(0, r2.filesDeleted);
        assertEquals(110 * MIB, r2.bytesAfter);
        assertTrue(r2.blockedBytes > 0L);
    }

    private static final String STEM_A =
            "aaaaaaaa-0000-0000-0000-000000000001";
    private static final String STEM_B =
            "bbbbbbbb-0000-0000-0000-000000000002";
    private static final String STEM_C =
            "cccccccc-0000-0000-0000-000000000003";
    private static final String STEM_D =
            "dddddddd-0000-0000-0000-000000000004";

    /* A jp2+raw (200 s), B jp2 only (older, 250 s),
     * C jp2+raw protected (oldest bundle, 290 s),
     * D sculpt2-raw (oldest file, 295 s). All inside
     * grace + pass-2 hard floor: pass 3 only. */
    private Map<String, File> tierFixture(long now)
            throws Exception {
        File dir = Files.createTempDirectory("ev9113t")
                .toFile();
        Map<String, File> f = new HashMap<>();
        f.put("dir", dir);
        f.put("aJp2", sparse(dir, STEM_A + ".jp2", 1000L,
                now - 200_000L));
        f.put("aRaw", sparse(dir, STEM_A + ".raw", 1000L,
                now - 199_000L));
        f.put("bJp2", sparse(dir, STEM_B + ".jp2", 1000L,
                now - 250_000L));
        f.put("cJp2", sparse(dir, STEM_C + ".jp2", 1000L,
                now - 290_000L));
        f.put("cRaw", sparse(dir, STEM_C + ".raw", 1000L,
                now - 289_000L));
        f.put("dRaw", sparse(dir,
                "sculpt2-raw/dd/" + STEM_D + ".raw", 1000L,
                now - 295_000L));
        return f;
    }

    /* Desk case 3: tier order A-forms -> B -> C-forms
     * -> D; floor from tier 1 alone leaves B/C/D;
     * unreachable floor still enforces the cap via
     * tiers 3-4 oldest-first. */
    @Test public void tierOrder() throws Exception {
        long now = System.currentTimeMillis();
        Set<String> prot = new HashSet<>(
                Arrays.asList(STEM_C));

        /* cap 5000, target 4500, total 6000: deleting
         * both A forms (tier 1) reaches 4000. Pure
         * mtime would have taken D, C, B first. */
        Map<String, File> f = tierFixture(now);
        TextureDiskCacheEvictor.Result r =
                TextureDiskCacheEvictor.evictIfNeeded(
                        Arrays.asList(f.get("dir")), 5000L,
                        now, 900_000L, true, prot);
        /* 9.120 intentional: redundant A raw goes,
         * then latched purge floor 0.90xcap takes
         * oldest only-copy jp2 (B); protected C/D
         * exempt, A jp2 survives. */
        assertEquals(4000L, r.bytesAfter);
        assertTrue(f.get("aJp2").exists());
        assertFalse(f.get("aRaw").exists());
        assertFalse(f.get("bJp2").exists());
        assertTrue(f.get("cJp2").exists());
        assertTrue(f.get("cRaw").exists());
        assertTrue(f.get("dRaw").exists());
        assertEquals(0, r.protectedDeleted);
        assertEquals(1, r.onlyCopyDeleted);

        /* cap 1500, target 1350: A -> B -> C reaches
         * 1000; D (tier 4, oldest file) still last. */
        f = tierFixture(now);
        r = TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(f.get("dir")), 1500L,
                now, 900_000L, true, prot);
        /* 9.118 intentional: protected C/D exempt
         * below cap+128MiB; A raw + B/A only-copy
         * jp2 go, residue is the protected set. */
        assertEquals(3000L, r.bytesAfter);
        assertFalse(f.get("bJp2").exists());
        assertTrue(f.get("cJp2").exists());
        assertTrue(f.get("cRaw").exists());
        assertTrue(f.get("dRaw").exists());
        assertEquals(0, r.protectedDeleted);
        assertEquals(2, r.onlyCopyDeleted);

        /* cap 1000, target 900: tiers demote, never
         * exempt -- everything goes, cap enforced. */
        f = tierFixture(now);
        r = TextureDiskCacheEvictor.evictIfNeeded(
                Arrays.asList(f.get("dir")), 1000L,
                now, 900_000L, true, prot);
        /* 9.118 intentional: protected residue stays
         * (hard ceiling is cap+128MiB, not cap). */
        assertEquals(3000L, r.bytesAfter);
        assertTrue(f.get("dRaw").exists());
        assertEquals(0, r.protectedDeleted);
        assertEquals(2, r.onlyCopyDeleted);

        /* Tier seam + protected-class path seam. */
        assertEquals(1, TextureDiskCacheEvictor
                .freshTier(false, false, 2));
        assertEquals(2, TextureDiskCacheEvictor
                .freshTier(false, false, 1));
        assertEquals(3, TextureDiskCacheEvictor
                .freshTier(true, false, 2));
        assertEquals(4, TextureDiskCacheEvictor
                .freshTier(true, false, 1));
        assertEquals(4, TextureDiskCacheEvictor
                .freshTier(false, true, 3));
        assertTrue(TextureDiskCacheEvictor
                .isProtectedClassRaw(new File(
                        "/x/tex2/baked-raw/ab/" + STEM_A
                                + ".raw")));
        assertFalse(TextureDiskCacheEvictor
                .isProtectedClassRaw(new File(
                        "/x/tex2/textures-raw/ab/" + STEM_A
                                + ".raw")));
    }

    /* Desk case 4: batching floor seam; latched retry
     * path (lastDiskEvictOverCap) unaffected. */
    @Test public void evictMinInterval() {
        /* 9.122 intentional: latched floor 20 s. */
        assertEquals(20_000L, TextureCache
                .evictMinIntervalMs(true, CAP + 1, CAP));
        assertEquals(0L, TextureCache.evictMinIntervalMs(
                true, CAP + 33 * MIB, CAP));
        /* 9.122 intentional: unlatched floor 30 s. */
        assertEquals(30_000L, TextureCache
                .evictMinIntervalMs(false, CAP + 1, CAP));
        assertEquals(20_000L, TextureCache
                .evictMinIntervalMs(true, CAP, CAP));
        long last = 1_000_000L;
        assertTrue(TextureCache.shouldRunEvict("byte",
                true, 0, last + 161_000L, last + 214_000L,
                last, true));
        assertFalse(TextureCache.shouldRunEvict("byte",
                true, 0, last + 161_000L, last + 214_000L,
                last, false));
    }

    /* Desk case 5: admission truth table with
     * pressure; latched rows identical to 9.112. */
    @Test public void admissionWithPressure() {
        long at91 = (long) (CAP * 0.91);
        long at89 = (long) (CAP * 0.89);
        /* Pressure, estimate >= 0.90xcap: far/unseen
         * defer; medium/close/bypass admit. */
        assertFalse(TextureCompressedCache.admitFetch(
                false, at91, CAP, false, 2, true));
        assertFalse(TextureCompressedCache.admitFetch(
                false, at91, CAP, false, -1, true));
        assertTrue(TextureCompressedCache.admitFetch(
                false, at91, CAP, false, 1, true));
        assertTrue(TextureCompressedCache.admitFetch(
                false, at91, CAP, false, 0, true));
        assertTrue(TextureCompressedCache.admitFetch(
                false, at91, CAP, true, 2, true));
        /* 9.118 intentional: far band starts at
         * 0.85, so at89 pressured defers; pressure
         * expired admits. */
        assertFalse(TextureCompressedCache.admitFetch(
                false, at89, CAP, false, 2, true));
        assertTrue(TextureCompressedCache.admitFetch(
                false, at91, CAP, false, 2, false));
        assertTrue(TextureCompressedCache.admitFetch(
                false, CAP + 100 * MIB, CAP, false, 2,
                false));
        /* Latched rows = 9.112, pressure irrelevant. */
        assertTrue(TextureCompressedCache.admitFetch(
                true, CAP + 100 * MIB, CAP, true, 2, true));
        assertTrue(TextureCompressedCache.admitFetch(
                true, CAP + 31 * MIB, CAP, false, 0, true));
        assertFalse(TextureCompressedCache.admitFetch(
                true, CAP + 33 * MIB, CAP, false, 0, true));
        assertFalse(TextureCompressedCache.admitFetch(
                true, CAP, CAP, false, 1, true));
        assertFalse(TextureCompressedCache.admitFetch(
                true, CAP, CAP, false, 2, false));
        /* 9.118 intentional: pressure band applies
         * latched too (far at ~cap defers). */
        assertFalse(TextureCompressedCache.admitFetch(
                true, CAP - 1, CAP, false, 2, true));
        assertTrue(TextureCompressedCache.admitFetch(
                true, CAP - 1, CAP, false, 2, false));
    }

    /* Desk case 6: download squeeze under pressure;
     * latched wins; decode-depth squeeze still mins. */
    @Test public void downloadCapWithPressure() {
        assertEquals(16, TextureCompressedCache
                .effectiveDownloadCap(128, 0, false, true));
        /* 9.120 intentional: latched squeeze 8 -> 16. */
        assertEquals(16, TextureCompressedCache
                .effectiveDownloadCap(128, 0, true, true));
        assertEquals(16, TextureCompressedCache
                .effectiveDownloadCap(128, 0, true, false));
        assertEquals(32, TextureCompressedCache /* 9.119 intentional: concurrency ceiling */
                .effectiveDownloadCap(128, 0, false,
                        false));
        assertEquals(8, TextureCompressedCache
                .effectiveDownloadCap(8, 0, false, true));
        assertEquals(8, TextureCompressedCache
                .effectiveDownloadCap(128, 100, false,
                        true));
    }

    /* Desk case 7: derived gate. Prim off under
     * pressure; Baked/Sculpt raw on under pressure;
     * latched off for all (9.112 behaviour kept). */
    @Test public void derivedGateWithPressure() {
        assertFalse(TextureCache.shouldWriteDerived(
                false, true, TextureClass.Prim));
        assertTrue(TextureCache.shouldWriteDerived(
                false, false, TextureClass.Prim));
        assertTrue(TextureCache.shouldWriteDerived(
                false, true, TextureClass.Baked));
        assertTrue(TextureCache.shouldWriteDerived(
                false, true, TextureClass.Sculpt));
        assertFalse(TextureCache.shouldWriteDerived(
                true, false, TextureClass.Prim));
        assertFalse(TextureCache.shouldWriteDerived(
                true, false, TextureClass.Baked));
        assertFalse(TextureCache.shouldWriteDerived(
                true, true, TextureClass.Sculpt));
        assertFalse(TextureCache.mayWriteSidecar(
                true, false, true));
        assertTrue(TextureCache.mayWriteSidecar(
                true, false, false));
        assertFalse(TextureCache.mayWriteSidecar(
                false, false, false));
    }

    /* Desk case 8: history hygiene + scan seams +
     * protected-stem registry + refetch counter. */
    @Test public void historyAndRegistry()
            throws Exception {
        TextureCache.clearDiskEvictHistoryForTest();
        TexturePriorityHints.clearForTest();
        TextureCache.cachePressureUntilMs =
                System.currentTimeMillis() + 90_000L;
        TextureCache.clearDiskEvictHistoryForTest();
        assertEquals(0L, TextureCache.cachePressureUntilMs);
        assertTrue(TextureCache.diskEvictHistorySummary()
                .contains("cachePressure"));

        /* Registry: 9.118 live buckets 0/1/2 +
         * selected/protected-class all in. */
        UUID close = UUID.randomUUID();
        UUID far = UUID.randomUUID();
        UUID sel = UUID.randomUUID();
        UUID sculpt = UUID.randomUUID();
        TexturePriorityHints.noteVisible(close, 1.0f);
        TexturePriorityHints.noteVisible(far, 100.0f);
        TexturePriorityHints.noteSelected(sel);
        TexturePriorityHints.noteProtectedClass(sculpt);
        Set<String> stems =
                TexturePriorityHints.protectedStems();
        assertTrue(stems.contains(
                close.toString().toLowerCase(Locale.US)));
        assertTrue(stems.contains(
                far.toString().toLowerCase(Locale.US)));
        assertTrue(stems.contains(
                sel.toString().toLowerCase(Locale.US)));
        assertTrue(stems.contains(
                sculpt.toString().toLowerCase(Locale.US)));
        TexturePriorityHints.clearForTest();
        assertTrue(TexturePriorityHints.protectedStems()
                .isEmpty());

        /* A deleting pass prints the new seams and
         * feeds the refetch counter exactly once per
         * evicted stem. */
        TextureCache.emergencyLatched = true;
        File dir = Files.createTempDirectory("ev9113h")
                .toFile();
        long now = System.currentTimeMillis();
        for (int i = 0; i < 10; i++) {
            sparse(dir, String.format(
                    "33333333-0000-0000-0000-%012d.jp2", i),
                    1000L, now - 180_000L);
        }
        TextureDiskCacheEvictor.Result r =
                TextureCache.runEvictPass(
                        Arrays.asList(dir), "byte",
                        9000L, 900_000L, now);
        assertTrue(r.pass3Deleted > 0);
        String summary =
                TextureCache.diskEvictHistorySummary();
        assertTrue(summary.contains("cachePressure"));
        assertTrue(summary.contains("protectedDeleted="));
        assertTrue(summary.contains("onlyCopyDeleted="));
        assertTrue(summary.contains("tempBytesBefore="));
        assertEquals(0L, TextureCache
                .refetchAfterEvictTotal());
        UUID evicted = UUID.fromString(
                r.deletedStems.get(0));
        TextureCache.noteJp2Commit(evicted);
        assertEquals(1L, TextureCache
                .refetchAfterEvictTotal());
        TextureCache.noteJp2Commit(evicted);
        assertEquals(1L, TextureCache
                .refetchAfterEvictTotal());
        TextureCache.clearDiskEvictHistoryForTest();
        assertEquals(0L, TextureCache
                .refetchAfterEvictTotal());
    }
}
